import json
import os
from datetime import datetime, timezone, timedelta
from decimal import Decimal
import boto3

dynamodb = boto3.resource('dynamodb')
TABLE_NAME = os.environ.get('TABLE_NAME', 'turno24_mensajes')
table = dynamodb.Table(TABLE_NAME)


class DecimalEncoder(json.JSONEncoder):
    def default(self, obj):
        if isinstance(obj, Decimal):
            return int(obj) if obj % 1 == 0 else float(obj)
        return super(DecimalEncoder, self).default(obj)


def hora_lima():
    lima_tz = timezone(timedelta(hours=-5))
    return datetime.now(lima_tz).strftime('%I:%M %p')


def build_response(status_code, body):
    return {
        'statusCode': status_code,
        'headers': {'Content-Type': 'application/json'},
        'body': json.dumps(body, cls=DecimalEncoder)
    }


def normalizar_rol(rol_raw: str) -> str:
    r = str(rol_raw or '').strip().upper()
    if r in ('PARTNER', 'TIENDA'):
        return 'PARTNER'
    if r == 'CLIENTE':
        return 'CLIENTE'
    return ''


def filtrar_vista_chat(item: dict, rol: str):
    """
    Filtra los mensajes visibles según el rol (CLIENTE o PARTNER) sin borrar nada de DynamoDB.
    Si el participante ocultó todos los mensajes hasta el momento, devuelve None para que no salga en su lista.
    """
    if not rol:
        return item

    mensajes = item.get('mensajes', [])
    corte = int(item.get('ocultoClienteHasta', 0)) if rol == 'CLIENTE' else int(item.get('ocultoPartnerHasta', 0))
    visibles = mensajes[corte:]

    if not visibles:
        return None

    copia = dict(item)
    copia['mensajes'] = visibles
    copia['ultimoMensaje'] = visibles[-1].get('texto', '')
    copia['hora'] = visibles[-1].get('hora', item.get('hora', ''))
    return copia


def seed_chats():
    demos = [
        {
            "chatId": "tienda-02_user-cliente-01",
            "tiendaId": "tienda-02",
            "tiendaNombre": "Minimarket El Sol 24 Horas",
            "clienteId": "user-cliente-01",
            "clienteNombre": "Josué More",
            "distancia": "A 350m",
            "enCamino": True,
            "noLeidosPartner": 1,
            "noLeidosCliente": 0,
            "ocultoClienteHasta": 0,
            "ocultoPartnerHasta": 0,
            "ultimoMensaje": "¿Buenas noches, aún tienen hielo de 1kg y agua sin gas de 2L?",
            "hora": "03:42 AM",
            "mensajes": [
                {
                    "emisor": "CLIENTE",
                    "texto": "¡Hola! ¿Tienen stock de hielo y agua mineral de 2 litros? ¿Atienden por ventanilla?",
                    "hora": "03:40 AM"
                },
                {
                    "emisor": "PARTNER",
                    "texto": "¡Hola! Sí tenemos ambos en stock. Estamos atendiendo por la ventanilla lateral iluminada.",
                    "hora": "03:41 AM"
                },
                {
                    "emisor": "CLIENTE",
                    "texto": "¿Buenas noches, aún tienen hielo de 1kg y agua sin gas de 2L?",
                    "hora": "03:42 AM"
                }
            ]
        },
        {
            "chatId": "tienda-01_user-cliente-01",
            "tiendaId": "tienda-01",
            "tiendaNombre": "Inkafarma Express 24H",
            "clienteId": "user-cliente-01",
            "clienteNombre": "Josué More",
            "distancia": "A 500m",
            "enCamino": False,
            "noLeidosPartner": 0,
            "noLeidosCliente": 0,
            "ocultoClienteHasta": 0,
            "ocultoPartnerHasta": 0,
            "ultimoMensaje": "Sí, contamos con Paracetamol 500mg en ventanilla nocturna.",
            "hora": "02:15 AM",
            "mensajes": [
                {
                    "emisor": "CLIENTE",
                    "texto": "Buenas noches, ¿tienen Paracetamol 500mg disponible?",
                    "hora": "02:14 AM"
                },
                {
                    "emisor": "PARTNER",
                    "texto": "Sí, contamos con Paracetamol 500mg en ventanilla nocturna.",
                    "hora": "02:15 AM"
                }
            ]
        }
    ]
    for item in demos:
        table.put_item(Item=item)
    return demos


def lambda_handler(event, context):
    try:
        http_context = event.get('requestContext', {}).get('http', {})
        method = http_context.get('method', '')
        raw_path = event.get('rawPath', '')
        path_params = event.get('pathParameters') or {}
        query_params = event.get('queryStringParameters') or {}
        chat_id_param = path_params.get('chatId')
        rol_query = normalizar_rol(query_params.get('rol', ''))

        # 1. OCULTAR CHAT PARA CLIENTE O PARTNER SIN BORRAR DE BD (POST /chats/ocultar)
        if method == 'POST' and raw_path.endswith('/ocultar'):
            data = json.loads(event.get('body') or '{}')
            chat_id = str(data.get('chatId', '')).strip()
            rol = normalizar_rol(data.get('rol', ''))

            if not chat_id or not rol:
                return build_response(400, {
                    "success": False,
                    "message": "Debes enviar chatId y rol (CLIENTE o PARTNER)"
                })

            existente = table.get_item(Key={'chatId': chat_id}).get('Item')
            if not existente:
                return build_response(404, {
                    "success": False,
                    "message": "Conversación no encontrada"
                })

            total_mensajes = len(existente.get('mensajes', []))
            if rol == 'CLIENTE':
                existente['ocultoClienteHasta'] = total_mensajes
                existente['noLeidosCliente'] = 0
            else:
                existente['ocultoPartnerHasta'] = total_mensajes
                existente['noLeidosPartner'] = 0

            table.put_item(Item=existente)
            return build_response(200, {
                "success": True,
                "message": "Chat eliminado de tu bandeja (historial respaldado por seguridad)"
            })

        # 2. MARCAR CHAT COMO LEÍDO (POST /chats/leido)
        if method == 'POST' and raw_path.endswith('/leido'):
            data = json.loads(event.get('body') or '{}')
            chat_id = str(data.get('chatId', '')).strip()
            rol = normalizar_rol(data.get('rol', ''))

            if not chat_id or not rol:
                return build_response(400, {
                    "success": False,
                    "message": "Debes enviar chatId y rol (CLIENTE o PARTNER)"
                })

            existente = table.get_item(Key={'chatId': chat_id}).get('Item')
            if existente:
                if rol == 'CLIENTE':
                    existente['noLeidosCliente'] = 0
                else:
                    existente['noLeidosPartner'] = 0
                table.put_item(Item=existente)

            return build_response(200, {
                "success": True,
                "message": "Mensajes marcados como leídos"
            })

        # 3. LISTAR CONVERSACIONES (GET /chats)
        if method == 'GET' and not chat_id_param:
            items = table.scan().get('Items', [])
            if rol_query:
                filtrados = []
                for it in items:
                    vista = filtrar_vista_chat(it, rol_query)
                    if vista is not None:
                        filtrados.append(vista)
                items = filtrados

            return build_response(200, {
                "success": True,
                "data": {"items": items}
            })

        # 4. OBTENER UN CHAT ESPECÍFICO (GET /chats/{chatId})
        if method == 'GET' and chat_id_param:
            item = table.get_item(Key={'chatId': chat_id_param}).get('Item')
            if not item:
                return build_response(200, {
                    "success": True,
                    "data": None
                })

            vista = filtrar_vista_chat(item, rol_query) if rol_query else item
            return build_response(200, {
                "success": True,
                "data": vista
            })

        # 5. CARGAR CHATS DEMO O ENVIAR MENSAJE (POST /chats)
        if method == 'POST':
            data = json.loads(event.get('body') or '{}')

            if data.get('seed') is True:
                creados = seed_chats()
                return build_response(200, {
                    "success": True,
                    "data": {"items": creados}
                })

            tienda_id = data.get('tiendaId', '').strip()
            tienda_nombre = data.get('tiendaNombre', 'Tienda 24/7').strip()
            cliente_id = data.get('clienteId', '').strip()
            cliente_nombre = data.get('clienteNombre', 'Cliente').strip()
            emisor = data.get('emisor', 'CLIENTE').upper()
            texto = data.get('texto', '').strip()
            chat_id = data.get('chatId') or f"{tienda_id}_{cliente_id}"

            if not texto or not chat_id:
                return build_response(400, {
                    "success": False,
                    "message": "Faltan datos del mensaje"
                })

            hora_actual = hora_lima()
            nuevo_msg = {
                "emisor": emisor,
                "texto": texto,
                "hora": hora_actual
            }

            existente = table.get_item(Key={'chatId': chat_id}).get('Item')
            en_camino = "camino" in texto.lower()

            if existente:
                historial = existente.get('mensajes', [])
                historial.append(nuevo_msg)

                no_leidos_partner = int(existente.get('noLeidosPartner', 0))
                no_leidos_cliente = int(existente.get('noLeidosCliente', 0))
                if emisor == 'CLIENTE':
                    no_leidos_partner += 1
                    no_leidos_cliente = 0
                else:
                    no_leidos_partner = 0
                    no_leidos_cliente += 1

                item_actualizado = {
                    "chatId": chat_id,
                    "tiendaId": existente.get('tiendaId', tienda_id),
                    "tiendaNombre": existente.get('tiendaNombre', tienda_nombre),
                    "clienteId": existente.get('clienteId', cliente_id),
                    "clienteNombre": existente.get('clienteNombre', cliente_nombre),
                    "distancia": existente.get('distancia', 'A 350m'),
                    "enCamino": True if en_camino else bool(existente.get('enCamino', False)),
                    "noLeidosPartner": no_leidos_partner,
                    "noLeidosCliente": no_leidos_cliente,
                    "ocultoClienteHasta": int(existente.get('ocultoClienteHasta', 0)),
                    "ocultoPartnerHasta": int(existente.get('ocultoPartnerHasta', 0)),
                    "ultimoMensaje": texto,
                    "hora": hora_actual,
                    "mensajes": historial
                }
            else:
                item_actualizado = {
                    "chatId": chat_id,
                    "tiendaId": tienda_id,
                    "tiendaNombre": tienda_nombre,
                    "clienteId": cliente_id,
                    "clienteNombre": cliente_nombre,
                    "distancia": "A 350m",
                    "enCamino": en_camino,
                    "noLeidosPartner": 1 if emisor == 'CLIENTE' else 0,
                    "noLeidosCliente": 0 if emisor == 'CLIENTE' else 1,
                    "ocultoClienteHasta": 0,
                    "ocultoPartnerHasta": 0,
                    "ultimoMensaje": texto,
                    "hora": hora_actual,
                    "mensajes": [nuevo_msg]
                }

            table.put_item(Item=item_actualizado)
            return build_response(200, {
                "success": True,
                "data": item_actualizado
            })

        return build_response(400, {"success": False, "message": "Ruta no soportada"})

    except Exception as e:
        return build_response(500, {"success": False, "message": str(e)})
