import json
import os
import uuid
import time
import random
import hashlib
import base64
import smtplib
from email.mime.text import MIMEText
from decimal import Decimal
import boto3

dynamodb = boto3.resource('dynamodb')
s3 = boto3.client('s3')

TABLE_NAME = os.environ.get('TABLE_NAME', 'turno24_tiendas')
S3_BUCKET = os.environ.get('S3_BUCKET', 'turno24-imagenes-jmore')
SMTP_EMAIL = os.environ.get('SMTP_EMAIL', '')
SMTP_PASSWORD = os.environ.get('SMTP_PASSWORD', '')
table = dynamodb.Table(TABLE_NAME)


class DecimalEncoder(json.JSONEncoder):
    def default(self, obj):
        if isinstance(obj, Decimal):
            return int(obj) if obj % 1 == 0 else float(obj)
        return super(DecimalEncoder, self).default(obj)


def hash_password(raw_pass: str) -> str:
    return hashlib.sha256(raw_pass.strip().encode('utf-8')).hexdigest()


def build_response(status_code, body):
    return {
        'statusCode': status_code,
        'headers': {'Content-Type': 'application/json'},
        'body': json.dumps(body, cls=DecimalEncoder)
    }


def enviar_correo_otp(destino: str, nombre_local: str, codigo: str):
    if not SMTP_EMAIL or not SMTP_PASSWORD:
        raise Exception("Faltan variables SMTP_EMAIL o SMTP_PASSWORD en Lambda")

    cuerpo = (
        f"Hola,\n\n"
        f"Recibimos una solicitud para restablecer la contraseña de tu negocio "
        f"({nombre_local}) en Turno 24.\n\n"
        f"Tu código de verificación es: {codigo}\n"
        f"Este código vence en 10 minutos.\n\n"
        f"Si no solicitaste este cambio, ignora este mensaje."
    )
    msg = MIMEText(cuerpo, 'plain', 'utf-8')
    msg['Subject'] = f"Turno 24 Partner - Código de recuperación: {codigo}"
    msg['From'] = SMTP_EMAIL
    msg['To'] = destino

    with smtplib.SMTP_SSL('smtp.gmail.com', 465) as server:
        server.login(SMTP_EMAIL, SMTP_PASSWORD)
        server.sendmail(SMTP_EMAIL, [destino], msg.as_string())


def limpiar_sensibles(tienda: dict) -> dict:
    copia = dict(tienda)
    copia.pop('passwordHash', None)
    copia.pop('resetOtp', None)
    copia.pop('resetOtpExp', None)
    return copia


def buscar_tienda(identificador: str):
    clave = identificador.strip().lower()
    items = table.scan().get('Items', [])
    return next(
        (
            t for t in items
            if str(t.get('correo', '')).strip().lower() == clave
            or str(t.get('ruc', '')).strip().lower() == clave
            or str(t.get('dniTitular', '')).strip().lower() == clave
        ),
        None
    )


def lambda_handler(event, context):
    try:
        http_ctx = event.get('requestContext', {}).get('http', {})
        method = http_ctx.get('method', '')
        raw_path = event.get('rawPath', '')
        path_params = event.get('pathParameters') or {}
        tienda_id = path_params.get('id')

        # 0. SUBIR IMAGEN A S3 (POST /tiendas/upload)
        if method == 'POST' and raw_path.endswith('/upload'):
            data = json.loads(event.get('body') or '{}')
            imagen_b64 = str(data.get('imagenBase64', '')).strip()
            carpeta = str(data.get('carpeta', 'general')).strip() or 'general'

            if not imagen_b64:
                return build_response(400, {
                    'success': False,
                    'message': 'No se recibió ninguna imagen'
                })

            if ',' in imagen_b64:
                imagen_b64 = imagen_b64.split(',', 1)[1]

            datos_binarios = base64.b64decode(imagen_b64)
            nombre_archivo = f"{carpeta}/{uuid.uuid4().hex}.jpg"

            s3.put_object(
                Bucket=S3_BUCKET,
                Key=nombre_archivo,
                Body=datos_binarios,
                ContentType='image/jpeg'
            )

            url_publica = f"https://{S3_BUCKET}.s3.amazonaws.com/{nombre_archivo}"
            return build_response(200, {
                'success': True,
                'url': url_publica
            })

        # 1. LOGIN PARTNER POR CORREO O RUC/DNI (POST /tiendas/login)
        if method == 'POST' and raw_path.endswith('/login'):
            data = json.loads(event.get('body') or '{}')
            identificador = str(data.get('correo') or data.get('ruc') or '').strip()
            password = str(data.get('password', '')).strip()

            if not identificador or not password:
                return build_response(400, {
                    'success': False,
                    'message': 'Ingresa tu correo personal (o RUC/DNI) y contraseña'
                })

            encontrada = buscar_tienda(identificador)
            if not encontrada:
                return build_response(404, {
                    'success': False,
                    'message': 'No existe un negocio registrado con ese correo o documento'
                })

            pass_guardada = str(encontrada.get('passwordHash', ''))
            if pass_guardada and pass_guardada != hash_password(password):
                return build_response(401, {
                    'success': False,
                    'message': 'Contraseña incorrecta'
                })

            return build_response(200, {
                'success': True,
                'message': 'Acceso Partner verificado',
                'data': limpiar_sensibles(encontrada)
            })

        # 2. ACCESO AUTOMÁTICO PARTNER CON GOOGLE (POST /tiendas/google)
        if method == 'POST' and raw_path.endswith('/google'):
            data = json.loads(event.get('body') or '{}')
            correo = str(data.get('correo', '')).strip().lower()

            if not correo:
                return build_response(400, {
                    'success': False,
                    'message': 'No se recibió el correo de Google'
                })

            encontrada = buscar_tienda(correo)
            if encontrada:
                return build_response(200, {
                    'success': True,
                    'registrado': True,
                    'message': 'Negocio encontrado',
                    'data': limpiar_sensibles(encontrada)
                })

            return build_response(200, {
                'success': True,
                'registrado': False,
                'message': 'Completa los datos de tu local para finalizar el registro'
            })

        # 3. SOLICITAR CÓDIGO DE RECUPERACIÓN PARTNER (POST /tiendas/recuperar)
        if method == 'POST' and raw_path.endswith('/recuperar'):
            data = json.loads(event.get('body') or '{}')
            correo = str(data.get('correo', '')).strip().lower()

            if not correo:
                return build_response(400, {'success': False, 'message': 'Ingresa tu correo personal'})

            encontrada = buscar_tienda(correo)
            if not encontrada or not str(encontrada.get('correo', '')).strip():
                return build_response(404, {
                    'success': False,
                    'message': 'No encontramos ningún negocio asociado a ese correo'
                })

            codigo = f"{random.randint(100000, 999999)}"
            encontrada['resetOtp'] = codigo
            encontrada['resetOtpExp'] = int(time.time()) + 600
            table.put_item(Item=encontrada)

            enviar_correo_otp(
                str(encontrada['correo']).strip(),
                encontrada.get('nombre', 'Tu negocio'),
                codigo
            )
            return build_response(200, {
                'success': True,
                'message': 'Código de verificación enviado a tu correo'
            })

        # 4. RESTABLECER CONTRASEÑA PARTNER (POST /tiendas/restablecer)
        if method == 'POST' and raw_path.endswith('/restablecer'):
            data = json.loads(event.get('body') or '{}')
            correo = str(data.get('correo', '')).strip().lower()
            codigo = str(data.get('codigo', '')).strip()
            nueva_clave = str(data.get('nuevaPassword', '')).strip()

            if len(nueva_clave) < 4:
                return build_response(400, {
                    'success': False,
                    'message': 'La nueva contraseña debe tener al menos 4 caracteres'
                })

            encontrada = buscar_tienda(correo)
            if not encontrada:
                return build_response(404, {'success': False, 'message': 'Negocio no encontrado'})

            otp_guardado = str(encontrada.get('resetOtp', ''))
            expira = int(encontrada.get('resetOtpExp', 0))

            if not otp_guardado or otp_guardado != codigo:
                return build_response(400, {'success': False, 'message': 'El código ingresado es incorrecto'})

            if int(time.time()) > expira:
                return build_response(400, {'success': False, 'message': 'El código expiró, solicita uno nuevo'})

            encontrada['passwordHash'] = hash_password(nueva_clave)
            encontrada.pop('resetOtp', None)
            encontrada.pop('resetOtpExp', None)
            table.put_item(Item=encontrada)

            return build_response(200, {
                'success': True,
                'message': 'Contraseña del negocio actualizada correctamente'
            })

        # 5. LISTAR TIENDAS (GET /tiendas)
        if method == 'GET' and not tienda_id:
            items = table.scan().get('Items', [])
            return build_response(200, {
                'success': True,
                'data': {'items': [limpiar_sensibles(it) for it in items]}
            })

        # 6. CREAR TIENDA (POST /tiendas)
        if method == 'POST':
            data = json.loads(event.get('body') or '{}', parse_float=Decimal)
            correo = str(data.get('correo', '')).strip().lower()
            if correo and buscar_tienda(correo):
                return build_response(409, {
                    'success': False,
                    'message': 'Ya existe un negocio registrado con ese correo personal'
                })

            nuevo_id = data.get('id') or f"tienda-{str(uuid.uuid4())[:6]}"
            raw_pass = str(data.get('password', '')).strip()

            item = {
                'id': nuevo_id,
                'nombre': data.get('nombre', ''),
                'categoria': data.get('categoria', ''),
                'direccion': data.get('direccion', ''),
                'distrito': data.get('distrito', ''),
                'modalidad': data.get('modalidad', ''),
                'modalidadVentanilla': data.get('modalidadVentanilla', data.get('modalidad', '')),
                'telefono': str(data.get('telefono', '')),
                'ruc': str(data.get('ruc', '')),
                'dniTitular': str(data.get('dniTitular', '')),
                'duenoNombre': data.get('duenoNombre', ''),
                'correo': correo,
                'authProvider': data.get('authProvider', 'LOCAL'),
                'rucVerificado': True,
                'estado': data.get('estado', 'ABIERTO'),
                'horario': data.get('horario', '24 horas'),
                'descripcion': data.get('descripcion', ''),
                'fotoUrl': data.get('fotoUrl', ''),
                'metodosPago': data.get('metodosPago', ['Efectivo', 'Yape', 'Plin']),
                'visitasHoy': int(data.get('visitasHoy', 0)),
                'latitud': Decimal(str(data.get('latitud', -12.1191))),
                'longitud': Decimal(str(data.get('longitud', -77.0305))),
                'productos': data.get('productos', [])
            }
            if raw_pass:
                item['passwordHash'] = hash_password(raw_pass)

            table.put_item(Item=item)
            return build_response(201, {
                'success': True,
                'message': 'Negocio registrado correctamente',
                'data': limpiar_sensibles(item)
            })

        # 7. ACTUALIZAR TIENDA (PUT /tiendas/{id})
        if method == 'PUT' and tienda_id:
            data = json.loads(event.get('body') or '{}', parse_float=Decimal)
            existente = table.get_item(Key={'id': tienda_id}).get('Item') or {}
            existente.update(data)
            existente['id'] = tienda_id
            if 'latitud' in existente:
                existente['latitud'] = Decimal(str(existente['latitud']))
            if 'longitud' in existente:
                existente['longitud'] = Decimal(str(existente['longitud']))
            table.put_item(Item=existente)
            return build_response(200, {'success': True, 'data': limpiar_sensibles(existente)})

        # 8. ELIMINAR TIENDA (DELETE /tiendas/{id})
        if method == 'DELETE' and tienda_id:
            table.delete_item(Key={'id': tienda_id})
            return build_response(200, {'success': True, 'message': 'Tienda eliminada'})

        return build_response(400, {'success': False, 'message': 'Ruta no soportada'})
    except Exception as e:
        return build_response(500, {'success': False, 'message': str(e)})
