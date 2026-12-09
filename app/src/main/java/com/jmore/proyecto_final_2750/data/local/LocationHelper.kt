package com.jmore.proyecto_final_2750.data.local

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import android.location.Location
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

data class UbicacionActual(
    val latitud: Double,
    val longitud: Double,
    val distritoTexto: String,
    val direccionCompleta: String = ""
)

@Singleton
class LocationHelper @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val fusedClient = LocationServices.getFusedLocationProviderClient(context)

    @SuppressLint("MissingPermission")
    suspend fun obtenerUbicacionActual(): UbicacionActual {
        val location = obtenerCoordenadas()
        val coordsValidasEnPeru = location != null && estaEnPeru(location.latitude, location.longitude)

        val lat = if (coordsValidasEnPeru) location!!.latitude else -12.1191
        val lng = if (coordsValidasEnPeru) location!!.longitude else -77.0305
        val (distrito, direccion) = obtenerDetallesGeocoder(lat, lng)

        return UbicacionActual(
            latitud = lat,
            longitud = lng,
            distritoTexto = distrito,
            direccionCompleta = direccion
        )
    }

    suspend fun obtenerDetallesPorCoordenadas(lat: Double, lng: Double): UbicacionActual {
        val (distrito, direccion) = obtenerDetallesGeocoder(lat, lng)
        return UbicacionActual(
            latitud = lat,
            longitud = lng,
            distritoTexto = distrito,
            direccionCompleta = direccion
        )
    }

    @Suppress("DEPRECATION")
    suspend fun buscarCoordenadasPorDireccion(consulta: String): UbicacionActual? =
        withContext(Dispatchers.IO) {
            try {
                val geocoder = Geocoder(context, Locale("es", "PE"))
                val textoBusqueda = if (consulta.contains("peru", ignoreCase = true) ||
                    consulta.contains("lima", ignoreCase = true)
                ) {
                    consulta
                } else {
                    "$consulta, Lima, Peru"
                }

                val resultados = geocoder.getFromLocationName(textoBusqueda, 1)
                val dir = resultados?.firstOrNull() ?: return@withContext null
                val lat = dir.latitude
                val lng = dir.longitude
                val (distrito, direccion) = obtenerDetallesGeocoder(lat, lng)

                UbicacionActual(
                    latitud = lat,
                    longitud = lng,
                    distritoTexto = distrito,
                    direccionCompleta = consulta.trim().ifBlank { direccion }
                )
            } catch (_: Exception) {
                null
            }
        }

    private fun estaEnPeru(lat: Double, lng: Double): Boolean {
        return lat in -18.5..0.0 && lng in -81.5..-68.5
    }

    @SuppressLint("MissingPermission")
    private suspend fun obtenerCoordenadas(): Location? {
        val fresca = withTimeoutOrNull(4000L) {
            suspendCancellableCoroutine<Location?> { cont ->
                val cts = CancellationTokenSource()
                fusedClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cts.token)
                    .addOnSuccessListener { loc -> if (cont.isActive) cont.resume(loc) }
                    .addOnFailureListener { if (cont.isActive) cont.resume(null) }
                cont.invokeOnCancellation { cts.cancel() }
            }
        }
        if (fresca != null) return fresca

        return suspendCancellableCoroutine { cont ->
            fusedClient.lastLocation
                .addOnSuccessListener { loc -> if (cont.isActive) cont.resume(loc) }
                .addOnFailureListener { if (cont.isActive) cont.resume(null) }
        }
    }

    @Suppress("DEPRECATION")
    private suspend fun obtenerDetallesGeocoder(lat: Double, lng: Double): Pair<String, String> =
        withContext(Dispatchers.IO) {
            try {
                val geocoder = Geocoder(context, Locale("es", "PE"))
                val direcciones = geocoder.getFromLocation(lat, lng, 1)
                val dir = direcciones?.firstOrNull()
                val distrito = dir?.subLocality ?: dir?.locality ?: "Miraflores"
                val ciudad = dir?.adminArea ?: "Lima"
                val calle = dir?.thoroughfare.orEmpty()
                val numero = dir?.subThoroughfare.orEmpty()

                val distritoFormateado = if (!distrito.equals(ciudad, ignoreCase = true)) {
                    "$distrito, $ciudad"
                } else {
                    distrito
                }

                val direccionCalle = when {
                    calle.isNotBlank() && numero.isNotBlank() -> "$calle $numero, $distrito"
                    calle.isNotBlank() -> "$calle, $distrito"
                    else -> dir?.getAddressLine(0)?.substringBefore(",") ?: "Av. Principal, $distrito"
                }

                Pair(distritoFormateado, direccionCalle)
            } catch (_: Exception) {
                Pair("Miraflores, Lima", "Av. José Larco 450, Miraflores")
            }
        }

    companion object {
        fun calcularDistanciaMetros(
            lat1: Double,
            lon1: Double,
            lat2: Double,
            lon2: Double
        ): Float {
            val resultados = FloatArray(1)
            Location.distanceBetween(lat1, lon1, lat2, lon2, resultados)
            return resultados[0]
        }

        fun formatearDistancia(metros: Float): String {
            return if (metros < 1000f) {
                "${metros.toInt()} m"
            } else {
                String.format(Locale.US, "%.1f km", metros / 1000f)
            }
        }
    }
}