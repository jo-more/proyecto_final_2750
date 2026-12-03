package com.jmore.proyecto_final_2750.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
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
    private val eventBus: UiEventBus
) : ViewModel() {

    private val _tiendas = MutableStateFlow<List<Tienda>>(emptyList())
    val tiendas: StateFlow<List<Tienda>> = _tiendas.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _tiendaPartnerId = MutableStateFlow<String?>(null)
    val tiendaPartnerId: StateFlow<String?> = _tiendaPartnerId.asStateFlow()

    init {
        cargarTiendas()
    }

    fun cargarTiendas() {
        viewModelScope.launch {
            _isLoading.value = true
            getTiendasUseCase()
                .onSuccess { listaRemota ->
                    _tiendas.value = listaRemota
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
        return _tiendas.value.find { it.id == id }
    }

    fun iniciarSesionPartner(rucOCorreo: String) {
        val limpio = rucOCorreo.trim()
        val encontrada = _tiendas.value.find {
            it.ruc.equals(limpio, ignoreCase = true) ||
                    it.nombre.contains(limpio, ignoreCase = true)
        } ?: _tiendas.value.find { it.id == "tienda-02" }
        ?: _tiendas.value.firstOrNull()

        _tiendaPartnerId.value = encontrada?.id
    }

    fun registrarNegocioPartner(
        nuevaTienda: Tienda,
        onRegistrado: () -> Unit
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            crearTiendaUseCase(nuevaTienda)
                .onSuccess { guardada ->
                    _tiendas.update { listOf(guardada) + it }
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
                    _tiendas.update { lista ->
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
                    _tiendas.update { lista -> lista.filterNot { it.id == id } }
                    if (_tiendaPartnerId.value == id) {
                        _tiendaPartnerId.value = _tiendas.value.firstOrNull()?.id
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