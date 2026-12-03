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
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

data class UbicacionActual(
    val latitud: Double,
    val longitud: Double,
    val distritoTexto: String
)

@Singleton
class LocationHelper @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val fusedClient = LocationServices.getFusedLocationProviderClient(context)

    @SuppressLint("MissingPermission")
    suspend fun obtenerUbicacionActual(): UbicacionActual {
        val location = obtenerCoordenadas()
        val lat = location?.latitude ?: -12.1191
        val lng = location?.longitude ?: -77.0305
        val distrito = obtenerNombreDistrito(lat, lng)

        return UbicacionActual(
            latitud = lat,
            longitud = lng,
            distritoTexto = distrito
        )
    }

    @SuppressLint("MissingPermission")
    private suspend fun obtenerCoordenadas(): Location? {
        val ultima = suspendCancellableCoroutine<Location?> { cont ->
            fusedClient.lastLocation
                .addOnSuccessListener { loc -> cont.resume(loc) }
                .addOnFailureListener { cont.resume(null) }
        }
        if (ultima != null) return ultima

        return suspendCancellableCoroutine { cont ->
            val cts = CancellationTokenSource()
            fusedClient.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, cts.token)
                .addOnSuccessListener { loc -> cont.resume(loc) }
                .addOnFailureListener { cont.resume(null) }
            cont.invokeOnCancellation { cts.cancel() }
        }
    }

    @Suppress("DEPRECATION")
    private suspend fun obtenerNombreDistrito(lat: Double, lng: Double): String =
        withContext(Dispatchers.IO) {
            try {
                val geocoder = Geocoder(context, Locale("es", "PE"))
                val direcciones = geocoder.getFromLocation(lat, lng, 1)
                val dir = direcciones?.firstOrNull()
                val distrito = dir?.subLocality ?: dir?.locality
                val ciudad = dir?.adminArea ?: "Lima"

                when {
                    !distrito.isNullOrBlank() && !distrito.equals(ciudad, ignoreCase = true) ->
                        "$distrito, $ciudad"
                    !distrito.isNullOrBlank() -> distrito
                    else -> "Lima, Perú"
                }
            } catch (_: Exception) {
                "Lima, Perú"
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