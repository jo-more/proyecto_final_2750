import json
import os
import uuid
import time
import random
import hashlib
import smtplib
from email.mime.text import MIMEText
import boto3

dynamodb = boto3.resource('dynamodb')
TABLE_NAME = os.environ.get('TABLE_NAME', 'turno24_usuarios')
SMTP_EMAIL = os.environ.get('SMTP_EMAIL', '')
SMTP_PASSWORD = os.environ.get('SMTP_PASSWORD', '')
table = dynamodb.Table(TABLE_NAME)


def hash_password(raw_pass: str) -> str:
    return hashlib.sha256(raw_pass.strip().encode('utf-8')).hexdigest()


def build_response(status_code, body):
    return {
        'statusCode': status_code,
        'headers': {'Content-Type': 'application/json'},
        'body': json.dumps(body)
    }


def enviar_correo_otp(destino: str, codigo: str):
    if not SMTP_EMAIL or not SMTP_PASSWORD:
        raise Exception("Faltan variables SMTP_EMAIL o SMTP_PASSWORD en Lambda")

    cuerpo = (
        f"Hola,\n\n"
        f"Tu código de recuperación para Turno 24 es: {codigo}\n"
        f"Este código vence en 10 minutos.\n\n"
        f"Si no solicitaste este cambio, ignora este mensaje."
    )
    msg = MIMEText(cuerpo, 'plain', 'utf-8')
    msg['Subject'] = f"Turno 24 - Código de recuperación: {codigo}"
    msg['From'] = SMTP_EMAIL
    msg['To'] = destino

    with smtplib.SMTP_SSL('smtp.gmail.com', 465) as server:
        server.login(SMTP_EMAIL, SMTP_PASSWORD)
        server.sendmail(SMTP_EMAIL, [destino], msg.as_string())


def buscar_por_correo(correo: str):
    items = table.scan().get('Items', [])
    return next(
        (u for u in items if str(u.get('correo', '')).strip().lower() == correo.lower()),
        None
    )


def limpiar_sensibles(usuario: dict) -> dict:
    copia = dict(usuario)
    copia.pop('passwordHash', None)
    copia.pop('resetOtp', None)
    copia.pop('resetOtpExp', None)
    return copia


def lambda_handler(event, context):
    try:
        http_ctx = event.get('requestContext', {}).get('http', {})
        method = http_ctx.get('method', '')
        raw_path = event.get('rawPath', '')
        data = json.loads(event.get('body') or '{}')

        # 1. REGISTRO MANUAL (POST /usuarios/registro)
        if method == 'POST' and raw_path.endswith('/registro'):
            nombre = str(data.get('nombre', '')).strip()
            correo = str(data.get('correo', '')).strip().lower()
            password = str(data.get('password', '')).strip()

            if not nombre or not correo or len(password) < 4:
                return build_response(400, {'success': False, 'message': 'Completa nombre, correo y clave (mín. 4 caracteres)'})

            if buscar_por_correo(correo):
                return build_response(409, {'success': False, 'message': 'Este correo ya está registrado'})

            nuevo = {
                'id': f"user-{str(uuid.uuid4())[:8]}",
                'nombre': nombre,
                'correo': correo,
                'telefono': str(data.get('telefono', '')),
                'rol': 'CLIENTE',
                'authProvider': 'LOCAL',
                'passwordHash': hash_password(password)
            }
            table.put_item(Item=nuevo)
            return build_response(201, {'success': True, 'data': limpiar_sensibles(nuevo)})

        # 2. LOGIN MANUAL (POST /usuarios/login)
        if method == 'POST' and raw_path.endswith('/login'):
            correo = str(data.get('correo', '')).strip().lower()
            password = str(data.get('password', '')).strip()
            usuario = buscar_por_correo(correo)

            if not usuario:
                return build_response(404, {'success': False, 'message': 'No existe una cuenta con ese correo'})

            pass_guardada = str(usuario.get('passwordHash', ''))
            if not pass_guardada or pass_guardada != hash_password(password):
                return build_response(401, {'success': False, 'message': 'Contraseña incorrecta'})

            return build_response(200, {'success': True, 'data': limpiar_sensibles(usuario)})

        # 3. ACCESO AUTOMÁTICO CON GOOGLE (POST /usuarios/google)
        if method == 'POST' and raw_path.endswith('/google'):
            correo = str(data.get('correo', '')).strip().lower()
            nombre = str(data.get('nombre', 'Usuario Google')).strip()

            if not correo:
                return build_response(400, {'success': False, 'message': 'No se recibió el correo de Google'})

            existente = buscar_por_correo(correo)
            if existente:
                return build_response(200, {'success': True, 'data': limpiar_sensibles(existente)})

            nuevo_google = {
                'id': f"user-{str(uuid.uuid4())[:8]}",
                'nombre': nombre,
                'correo': correo,
                'telefono': '',
                'rol': 'CLIENTE',
                'authProvider': 'GOOGLE'
            }
            table.put_item(Item=nuevo_google)
            return build_response(201, {'success': True, 'data': limpiar_sensibles(nuevo_google)})

        # 4. SOLICITAR CÓDIGO DE RECUPERACIÓN (POST /usuarios/recuperar)
        if method == 'POST' and raw_path.endswith('/recuperar'):
            correo = str(data.get('correo', '')).strip().lower()
            usuario = buscar_por_correo(correo)

            if not usuario:
                return build_response(404, {'success': False, 'message': 'No encontramos ninguna cuenta con ese correo'})

            codigo = f"{random.randint(100000, 999999)}"
            usuario['resetOtp'] = codigo
            usuario['resetOtpExp'] = int(time.time()) + 600  # 10 minutos
            table.put_item(Item=usuario)

            enviar_correo_otp(correo, codigo)
            return build_response(200, {'success': True, 'message': 'Código enviado a tu correo'})

        # 5. VALIDAR CÓDIGO Y CAMBIAR CONTRASEÑA (POST /usuarios/restablecer)
        if method == 'POST' and raw_path.endswith('/restablecer'):
            correo = str(data.get('correo', '')).strip().lower()
            codigo = str(data.get('codigo', '')).strip()
            nueva_clave = str(data.get('nuevaPassword', '')).strip()

            if len(nueva_clave) < 4:
                return build_response(400, {'success': False, 'message': 'La nueva contraseña debe tener al menos 4 caracteres'})

            usuario = buscar_por_correo(correo)
            if not usuario:
                return build_response(404, {'success': False, 'message': 'Usuario no encontrado'})

            otp_guardado = str(usuario.get('resetOtp', ''))
            expira = int(usuario.get('resetOtpExp', 0))

            if not otp_guardado or otp_guardado != codigo:
                return build_response(400, {'success': False, 'message': 'El código ingresado es incorrecto'})

            if int(time.time()) > expira:
                return build_response(400, {'success': False, 'message': 'El código ha expirado, solicita uno nuevo'})

            usuario['passwordHash'] = hash_password(nueva_clave)
            usuario.pop('resetOtp', None)
            usuario.pop('resetOtpExp', None)
            table.put_item(Item=usuario)

            return build_response(200, {'success': True, 'message': 'Contraseña actualizada correctamente'})

        return build_response(400, {'success': False, 'message': 'Ruta no soportada'})
    except Exception as e:
        return build_response(500, {'success': False, 'message': str(e)})
