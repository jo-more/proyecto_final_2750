package com.jmore.proyecto_final_2750.data.local

import android.content.Context
import android.speech.tts.TextToSpeech
import com.google.android.gms.maps.model.LatLng
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

data class PasoNavegacion(
    val instruccion: String,
    val distanciaMetros: Int,
    val punto: LatLng
)

data class RutaCalculada(
    val puntosPolyline: List<LatLng>,
    val distanciaTotalTexto: String,
    val duracionMinutos: Int,
    val pasos: List<PasoNavegacion>
)

@Singleton
class NavigationRouteHelper @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val httpClient = OkHttpClient()
    private var tts: TextToSpeech? = null
    private var ttsListo = false

    fun inicializarVoz() {
        if (tts != null) return
        tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val res = tts?.setLanguage(Locale("es", "PE"))
                if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                    tts?.setLanguage(Locale("es", "ES"))
                }
                tts?.setSpeechRate(1.02f)
                ttsListo = true
            }
        }
    }

    fun hablar(texto: String, silenciado: Boolean = false) {
        if (silenciado || !ttsListo || texto.isBlank()) return
        tts?.speak(texto, TextToSpeech.QUEUE_FLUSH, null, "turno24_nav")
    }

    fun detenerVoz() {
        tts?.stop()
    }

    suspend fun calcularRuta(origen: LatLng, destino: LatLng, nombreDestino: String): RutaCalculada =
        withContext(Dispatchers.IO) {
            try {
                val url = "https://router.project-osrm.org/route/v1/foot/" +
                        "${origen.longitude},${origen.latitude};${destino.longitude},${destino.latitude}" +
                        "?overview=full&geometries=geojson&steps=true"

                val request = Request.Builder().url(url).build()
                val response = httpClient.newCall(request).execute()
                val body = response.body?.string().orEmpty()
                val json = JSONObject(body)
                val route = json.getJSONArray("routes").getJSONObject(0)

                val distTotal = route.getDouble("distance").toFloat()
                val duracionSeg = route.getDouble("duration")
                val minutos = (duracionSeg / 60.0).toInt().coerceAtLeast(1)

                val coordsJson = route.getJSONObject("geometry").getJSONArray("coordinates")
                val polyline = mutableListOf<LatLng>()
                for (i in 0 until coordsJson.length()) {
                    val par = coordsJson.getJSONArray(i)
                    polyline.add(LatLng(par.getDouble(1), par.getDouble(0)))
                }

                val pasos = mutableListOf<PasoNavegacion>()
                val legs = route.getJSONArray("legs")
                if (legs.length() > 0) {
                    val stepsJson = legs.getJSONObject(0).getJSONArray("steps")
                    for (i in 0 until stepsJson.length()) {
                        val st = stepsJson.getJSONObject(i)
                        val maneuver = st.getJSONObject("maneuver")
                        val tipo = maneuver.optString("type", "continue")
                        val mod = maneuver.optString("modifier", "")
                        val calle = st.optString("name", "").ifBlank { "la vía" }
                        val distPaso = st.optDouble("distance", 0.0).toInt()
                        val loc = maneuver.getJSONArray("location")
                        val puntoPaso = LatLng(loc.getDouble(1), loc.getDouble(0))

                        val textoPaso = traducirManiobra(tipo, mod, calle, distPaso, nombreDestino)
                        pasos.add(PasoNavegacion(textoPaso, distPaso, puntoPaso))
                    }
                }

                if (pasos.isEmpty()) {
                    pasos.add(PasoNavegacion("Dirígete hacia $nombreDestino", distTotal.toInt(), origen))
                    pasos.add(PasoNavegacion("Has llegado a $nombreDestino", 0, destino))
                }

                RutaCalculada(
                    puntosPolyline = if (polyline.size >= 2) polyline else listOf(origen, destino),
                    distanciaTotalTexto = LocationHelper.formatearDistancia(distTotal),
                    duracionMinutos = minutos,
                    pasos = pasos
                )
            } catch (_: Exception) {
                val dist = LocationHelper.calcularDistanciaMetros(
                    origen.latitude, origen.longitude, destino.latitude, destino.longitude
                )
                RutaCalculada(
                    puntosPolyline = listOf(origen, destino),
                    distanciaTotalTexto = LocationHelper.formatearDistancia(dist),
                    duracionMinutos = ((dist / 80f).toInt()).coerceAtLeast(1),
                    pasos = listOf(
                        PasoNavegacion("Avanza directo hacia $nombreDestino (${LocationHelper.formatearDistancia(dist)})", dist.toInt(), origen),
                        PasoNavegacion("Has llegado a $nombreDestino", 0, destino)
                    )
                )
            }
        }

    private fun traducirManiobra(
        tipo: String,
        modifier: String,
        calle: String,
        metros: Int,
        destino: String
    ): String {
        if (tipo == "arrive") return "Has llegado a $destino"
        val giro = when {
            modifier.contains("left") -> "Gira a la izquierda"
            modifier.contains("right") -> "Gira a la derecha"
            modifier.contains("uturn") -> "Da vuelta en U"
            tipo == "depart" -> "Inicia el recorrido"
            else -> "Continúa recto"
        }
        val tramo = if (metros > 15) " por $metros metros" else ""
        return "$giro hacia $calle$tramo"
    }
}