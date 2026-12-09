package com.jmore.proyecto_final_2750.data.local

import android.util.Log
import com.jmore.proyecto_final_2750.domain.model.Tienda
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class GeminiRespuestaNocturna(
    val texto: String,
    val tiendaRecomendada: Tienda?
)

object GeminiAssistantHelper {

    const val GEMINI_API_KEY = "AQ.Ab8RN6JzKZb2aaLRuTG-AFAKC2jbFUXLr3PS7BdHN_ES9IhSMQ"

    private class GeminiHttpException(val code: Int, message: String) : Exception(message)

    suspend fun consultarInventarioNocturno(
        consultaUsuario: String,
        tiendas: List<Tienda>
    ): GeminiRespuestaNocturna = withContext(Dispatchers.IO) {
        if (GEMINI_API_KEY.isBlank()) {
            return@withContext fallbackLocal(consultaUsuario, tiendas)
        }

        try {
            val catalogoJson = JSONArray()
            tiendas.forEach { t ->
                val prods = JSONArray()
                t.productos.forEach { p ->
                    prods.put(
                        JSONObject().apply {
                            put("nombre", p.nombre)
                            put("detalle", p.detalle)
                            put("precio", p.precio)
                            put("stock", p.stock)
                            put("disponible", p.disponible)
                        }
                    )
                }
                catalogoJson.put(
                    JSONObject().apply {
                        put("id", t.id)
                        put("nombre", t.nombre)
                        put("categoria", t.categoria)
                        put("distrito", t.distrito)
                        put("estado", t.estadoLabel)
                        put("modalidad", t.modalidadVentanilla.ifBlank { t.modalidad })
                        put("distancia", t.distancia)
                        put("descripcion", t.descripcion)
                        put("productos", prods)
                    }
                )
            }

            val promptSistema = """
                Eres "Nocturna IA", el asistente virtual de la app Turno 24 en Perú.
                Ayudas a usuarios de madrugada a encontrar farmacias, minimarkets, comida o grifos abiertos según este catálogo real en JSON:
                $catalogoJson
                
                Mensaje del usuario: "$consultaUsuario"
                
                Reglas estrictas:
                1. Responde en español natural, directo y empático (máximo 3 líneas).
                2. Si el usuario solo saluda (ej. "hola", "buenas"), salúdalo brevemente, pregúntale qué necesita esta noche y deja "tiendaId" vacío ("").
                3. Si pide un producto, comida o tiene una urgencia (ej. "me duele la cabeza"), prioriza tiendas con estado "Abierto ahora" o "Cierra pronto" que cubran esa necesidad y pon su "id" en "tiendaId".
                4. Devuelve ÚNICAMENTE un objeto JSON válido con esta estructura:
                   {"respuesta": "tu mensaje aquí", "tiendaId": "id_de_la_tienda_o_vacio"}
            """.trimIndent()

            val bodyJson = JSONObject().apply {
                put(
                    "contents",
                    JSONArray().put(
                        JSONObject().put(
                            "parts",
                            JSONArray().put(JSONObject().put("text", promptSistema))
                        )
                    )
                )
                put(
                    "generationConfig",
                    JSONObject().apply {
                        put("temperature", 0.35)
                        put("responseMimeType", "application/json")
                    }
                )
            }.toString()

            val rawResponse = ejecutarConReintentos(bodyJson)

            val root = JSONObject(rawResponse)
            val textContent = root
                .getJSONArray("candidates")
                .getJSONObject(0)
                .getJSONObject("content")
                .getJSONArray("parts")
                .getJSONObject(0)
                .getString("text")
                .replace("```json", "")
                .replace("```", "")
                .trim()

            val parsed = JSONObject(textContent)
            val respuestaTexto = parsed.optString("respuesta").ifBlank {
                "Encontré esta opción disponible para ayudarte a esta hora:"
            }
            val tiendaId = parsed.optString("tiendaId").trim()
            val tiendaMatch = if (tiendaId.isNotEmpty()) tiendas.find { it.id == tiendaId } else null

            GeminiRespuestaNocturna(
                texto = respuestaTexto,
                tiendaRecomendada = tiendaMatch
            )
        } catch (e: Exception) {
            Log.w("NocturnaIA", "Usando respaldo local por error en Gemini: ${e.message}")
            fallbackLocal(consultaUsuario, tiendas)
        }
    }

    private suspend fun ejecutarConReintentos(bodyJson: String): String {
        val intentos = listOf(
            "gemini-3.5-flash-lite",
            "gemini-3.5-flash-lite",
            "gemini-3.5-flash"
        )
        var ultimoError: Exception = Exception("Sin respuesta de Gemini")

        for ((indice, modelo) in intentos.withIndex()) {
            try {
                return llamarModeloGemini(modelo, bodyJson)
            } catch (e: GeminiHttpException) {
                ultimoError = e
                if (e.code in listOf(429, 500, 503, 504) && indice < intentos.lastIndex) {
                    delay(1200L)
                } else if (e.code !in listOf(404, 429, 500, 503, 504)) {
                    throw e
                }
            }
        }
        throw ultimoError
    }

    private fun llamarModeloGemini(modelo: String, bodyJson: String): String {
        val url = URL("https://generativelanguage.googleapis.com/v1beta/models/$modelo:generateContent?key=$GEMINI_API_KEY")
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            setRequestProperty("x-goog-api-key", GEMINI_API_KEY)
            connectTimeout = 15000
            readTimeout = 20000
            doOutput = true
        }

        conn.outputStream.use { os ->
            os.write(bodyJson.toByteArray(Charsets.UTF_8))
        }

        val code = conn.responseCode
        return if (code in 200..299) {
            conn.inputStream.bufferedReader().use { it.readText() }
        } else {
            val err = conn.errorStream?.bufferedReader()?.use { it.readText() }.orEmpty()
            throw GeminiHttpException(code, "HTTP $code: $err")
        }
    }

    private fun fallbackLocal(
        consulta: String,
        tiendas: List<Tienda>
    ): GeminiRespuestaNocturna {
        val q = consulta.trim().lowercase()
        val saludos = listOf("hola", "buenas", "buenos dias", "buenas tardes", "buenas noches", "hey", "holi")
        if (saludos.any { q == it || q == "$it!" }) {
            return GeminiRespuestaNocturna(
                texto = "¡Hola! Dime qué producto, medicamento o comida buscas esta noche y reviso qué locales abiertos lo tienen en stock.",
                tiendaRecomendada = null
            )
        }

        val categoriaInferida = when {
            listOf("cabeza", "dolor", "fiebre", "gripe", "pastilla", "farmacia", "botica", "paracetamol").any { q.contains(it) } -> "Farmacia"
            listOf("comer", "hambre", "sanguche", "cafe", "caliente", "hamburguesa", "pollo").any { q.contains(it) } -> "Comida"
            listOf("gasolina", "grifo", "bateria", "llanta", "combustible").any { q.contains(it) } -> "Grifo"
            else -> null
        }

        val palabras = q.split(" ").filter { it.length > 3 }
        val coincidencia = tiendas.firstOrNull { tienda ->
            val productosTexto = tienda.productos.joinToString(" ") { "${it.nombre} ${it.detalle}" }
            val contenido = "${tienda.nombre} ${tienda.categoria} ${tienda.descripcion} $productosTexto".lowercase()
            palabras.any { contenido.contains(it) }
        }
            ?: categoriaInferida?.let { cat ->
                tiendas.firstOrNull { it.categoriaNormalizada == cat && it.esAbierto }
                    ?: tiendas.firstOrNull { it.categoriaNormalizada == cat }
            }
            ?: tiendas.firstOrNull { it.esAbierto }
            ?: tiendas.firstOrNull()

        val texto = if (coincidencia != null) {
            "Encontré esta opción abierta disponible para tu consulta nocturna:"
        } else {
            "Por ahora no hay locales registrados con ese producto, pero puedes revisar el mapa 24/7."
        }
        return GeminiRespuestaNocturna(texto = texto, tiendaRecomendada = coincidencia)
    }
}