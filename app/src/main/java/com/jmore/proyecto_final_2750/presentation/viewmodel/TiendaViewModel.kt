package com.jmore.proyecto_final_2750.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jmore.proyecto_final_2750.data.local.LocationHelper
import com.jmore.proyecto_final_2750.data.local.SessionManager
import com.jmore.proyecto_final_2750.data.local.UbicacionActual
import com.jmore.proyecto_final_2750.domain.model.Producto
import com.jmore.proyecto_final_2750.domain.model.Tienda
import com.jmore.proyecto_final_2750.domain.usecase.ActualizarTiendaUseCase
import com.jmore.proyecto_final_2750.domain.usecase.CrearTiendaUseCase
import com.jmore.proyecto_final_2750.domain.usecase.EliminarTiendaUseCase
import com.jmore.proyecto_final_2750.domain.usecase.GetTiendasUseCase
import com.jmore.proyecto_final_2750.presentation.event.UiEvent
import com.jmore.proyecto_final_2750.presentation.event.UiEventBus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class TiendaViewModel @Inject constructor(
    private val getTiendasUseCase: GetTiendasUseCase,
    private val crearTiendaUseCase: CrearTiendaUseCase,
    private val actualizarTiendaUseCase: ActualizarTiendaUseCase,
    private val eliminarTiendaUseCase: EliminarTiendaUseCase,
    private val locationHelper: LocationHelper,
    private val sessionManager: SessionManager,
    private val eventBus: UiEventBus
) : ViewModel() {

    private val _tiendasRaw = MutableStateFlow<List<Tienda>>(emptyList())

    private val _ubicacionUsuario = MutableStateFlow<UbicacionActual?>(null)
    val ubicacionUsuario: StateFlow<UbicacionActual?> = _ubicacionUsuario.asStateFlow()

    private val _radioKm = MutableStateFlow(sessionManager.obtenerRadioKm())
    val radioKm: StateFlow<Float> = _radioKm.asStateFlow()

    val tiendas: StateFlow<List<Tienda>> = combine(
        _tiendasRaw,
        _ubicacionUsuario,
        _radioKm
    ) { lista, ubicacion, radio ->
        if (ubicacion == null) {
            lista
        } else {
            lista.map { tienda ->
                val metros = LocationHelper.calcularDistanciaMetros(
                    ubicacion.latitud,
                    ubicacion.longitud,
                    tienda.latitud,
                    tienda.longitud
                )
                Pair(
                    metros,
                    tienda.copy(distancia = LocationHelper.formatearDistancia(metros))
                )
            }
                .filter { (metros, _) -> radio <= 0f || metros <= radio * 1000f }
                .sortedBy { (metros, _) -> metros }
                .map { (_, tiendaConDistancia) -> tiendaConDistancia }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _tiendaPartnerId = MutableStateFlow<String?>(null)
    val tiendaPartnerId: StateFlow<String?> = _tiendaPartnerId.asStateFlow()

    init {
        cargarTiendas()
    }

    fun actualizarUbicacionGps() {
        viewModelScope.launch {
            val ubicacion = locationHelper.obtenerUbicacionActual()
            _ubicacionUsuario.value = ubicacion
        }
    }

    fun cambiarRadioKm(nuevoRadio: Float) {
        sessionManager.guardarRadioKm(nuevoRadio)
        _radioKm.value = nuevoRadio
    }

    fun cargarTiendas() {
        viewModelScope.launch {
            _isLoading.value = true
            getTiendasUseCase()
                .onSuccess { listaRemota ->
                    _tiendasRaw.value = listaRemota
                    if (_tiendaPartnerId.value == null) {
                        _tiendaPartnerId.value = listaRemota
                            .find { it.id == "tienda-02" }?.id
                            ?: listaRemota.firstOrNull()?.id
                    }
                }
                .onFailure { error ->
                    eventBus.sendEvent(
                        UiEvent.MostrarMensaje(error.message ?: "Error al cargar tiendas desde AWS")
                    )
                }
            _isLoading.value = false
        }
    }

    fun obtenerPorId(id: String?): Tienda? {
        return tiendas.value.find { it.id == id } ?: _tiendasRaw.value.find { it.id == id }
    }

    fun iniciarSesionPartner(rucOCorreo: String) {
        val limpio = rucOCorreo.trim()
        val encontrada = _tiendasRaw.value.find {
            it.ruc.equals(limpio, ignoreCase = true) ||
                    it.nombre.contains(limpio, ignoreCase = true)
        } ?: _tiendasRaw.value.find { it.id == "tienda-02" }
        ?: _tiendasRaw.value.firstOrNull()

        _tiendaPartnerId.value = encontrada?.id
    }

    fun registrarNegocioPartner(
        nuevaTienda: Tienda,
        onRegistrado: () -> Unit
    ) {
        val gps = _ubicacionUsuario.value
        val tiendaConCoords = if (gps != null) {
            nuevaTienda.copy(latitud = gps.latitud, longitud = gps.longitud)
        } else {
            nuevaTienda
        }

        viewModelScope.launch {
            _isLoading.value = true
            crearTiendaUseCase(tiendaConCoords)
                .onSuccess { guardada ->
                    _tiendasRaw.update { listOf(guardada) + it }
                    _tiendaPartnerId.value = guardada.id
                    eventBus.sendEvent(UiEvent.MostrarMensaje("Negocio verificado y publicado en AWS"))
                    onRegistrado()
                }
                .onFailure { error ->
                    eventBus.sendEvent(
                        UiEvent.MostrarMensaje(error.message ?: "Error al registrar negocio")
                    )
                }
            _isLoading.value = false
        }
    }

    fun actualizarTienda(tiendaActualizada: Tienda) {
        viewModelScope.launch {
            _isLoading.value = true
            actualizarTiendaUseCase(tiendaActualizada)
                .onSuccess { guardada ->
                    _tiendasRaw.update { lista ->
                        lista.map { if (it.id == guardada.id) guardada else it }
                    }
                    eventBus.sendEvent(UiEvent.MostrarMensaje("Cambios guardados en vivo"))
                }
                .onFailure { error ->
                    eventBus.sendEvent(
                        UiEvent.MostrarMensaje(error.message ?: "Error al actualizar local")
                    )
                }
            _isLoading.value = false
        }
    }

    fun cambiarEstadoRapido(tiendaId: String, nuevoEstado: String) {
        val actual = obtenerPorId(tiendaId) ?: return
        actualizarTienda(
            actual.copy(
                estado = nuevoEstado,
                ultimaConfirmacion = "Actualizado recién"
            )
        )
    }

    fun guardarProducto(tiendaId: String, producto: Producto) {
        val actual = obtenerPorId(tiendaId) ?: return
        val productoConId = if (producto.id.isBlank()) {
            producto.copy(id = "prod-${UUID.randomUUID().toString().take(6)}")
        } else {
            producto
        }

        val existe = actual.productos.any { it.id == productoConId.id }
        val listaActualizada = if (existe) {
            actual.productos.map { if (it.id == productoConId.id) productoConId else it }
        } else {
            listOf(productoConId) + actual.productos
        }

        actualizarTienda(actual.copy(productos = listaActualizada))
    }

    fun eliminarProducto(tiendaId: String, productoId: String) {
        val actual = obtenerPorId(tiendaId) ?: return
        val listaActualizada = actual.productos.filterNot { it.id == productoId }
        actualizarTienda(actual.copy(productos = listaActualizada))
    }

    fun eliminarTienda(id: String, onEliminado: () -> Unit = {}) {
        viewModelScope.launch {
            _isLoading.value = true
            eliminarTiendaUseCase(id)
                .onSuccess {
                    _tiendasRaw.update { lista -> lista.filterNot { it.id == id } }
                    if (_tiendaPartnerId.value == id) {
                        _tiendaPartnerId.value = _tiendasRaw.value.firstOrNull()?.id
                    }
                    eventBus.sendEvent(UiEvent.MostrarMensaje("Negocio dado de baja en AWS"))
                    onEliminado()
                }
                .onFailure { error ->
                    eventBus.sendEvent(
                        UiEvent.MostrarMensaje(error.message ?: "Error al eliminar local")
                    )
                }
            _isLoading.value = false
        }
    }
}