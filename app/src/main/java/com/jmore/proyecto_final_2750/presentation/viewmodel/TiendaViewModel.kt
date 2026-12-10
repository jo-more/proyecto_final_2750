package com.jmore.proyecto_final_2750.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jmore.proyecto_final_2750.data.local.LocationHelper
import com.jmore.proyecto_final_2750.data.local.NavigationRouteHelper
import com.jmore.proyecto_final_2750.data.local.SessionManager
import com.jmore.proyecto_final_2750.data.local.UbicacionActual
import com.jmore.proyecto_final_2750.domain.model.Producto
import com.jmore.proyecto_final_2750.domain.model.Tienda
import com.jmore.proyecto_final_2750.domain.repository.TiendaRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TiendaViewModel @Inject constructor(
    private val repository: TiendaRepository,
    val locationHelper: LocationHelper,
    private val sessionManager: SessionManager,
    val routeHelper: NavigationRouteHelper
) : ViewModel() {

    private var todasLasTiendas: List<Tienda> = emptyList()

    private val _tiendas = MutableStateFlow<List<Tienda>>(emptyList())
    val tiendas: StateFlow<List<Tienda>> = _tiendas.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorPartner = MutableStateFlow<String?>(null)
    val errorPartner: StateFlow<String?> = _errorPartner.asStateFlow()

    private val _mensajeExito = MutableStateFlow<String?>(null)
    val mensajeExito: StateFlow<String?> = _mensajeExito.asStateFlow()

    private val _tiendaPartnerId = MutableStateFlow<String?>(
        sessionManager.obtenerSesion()?.tiendaId?.takeIf { it.isNotBlank() }
    )
    val tiendaPartnerId: StateFlow<String?> = _tiendaPartnerId.asStateFlow()

    private val _ubicacionUsuario = MutableStateFlow<UbicacionActual?>(null)
    val ubicacionUsuario: StateFlow<UbicacionActual?> = _ubicacionUsuario.asStateFlow()

    private val _radioKm = MutableStateFlow(sessionManager.obtenerRadioKm())
    val radioKm: StateFlow<Float> = _radioKm.asStateFlow()

    init {
        cargarTiendas()
        actualizarUbicacionGps()
    }

    fun actualizarUbicacionGps() {
        viewModelScope.launch {
            val ubicacion = locationHelper.obtenerUbicacionActual()
            _ubicacionUsuario.value = ubicacion
            if (todasLasTiendas.isNotEmpty()) {
                recalcularListaVisible()
            }
        }
    }

    fun cambiarRadioKm(km: Float) {
        _radioKm.value = km
        sessionManager.guardarRadioKm(km)
        recalcularListaVisible()
    }

    fun cargarTiendas() {
        viewModelScope.launch {
            _isLoading.value = true
            repository.getTiendas()
                .onSuccess { lista ->
                    todasLasTiendas = lista
                    recalcularListaVisible()
                }
                .onFailure { _errorPartner.value = it.message }
            _isLoading.value = false
        }
    }

    private fun recalcularListaVisible() {
        val ubicacion = _ubicacionUsuario.value
        val radio = _radioKm.value

        if (ubicacion == null) {
            _tiendas.value = todasLasTiendas
            return
        }

        val conDistancia = todasLasTiendas.map { tienda ->
            val metros = LocationHelper.calcularDistanciaMetros(
                ubicacion.latitud,
                ubicacion.longitud,
                tienda.latitud,
                tienda.longitud
            )
            tienda.copy(distancia = LocationHelper.formatearDistancia(metros)) to metros
        }

        val filtradas = if (radio > 0f) {
            val limiteMetros = radio * 1000f
            conDistancia.filter { (_, metros) -> metros <= limiteMetros }
        } else {
            conDistancia
        }

        _tiendas.value = filtradas
            .sortedBy { (_, metros) -> metros }
            .map { (tienda, _) -> tienda }
    }

    fun iniciarSesionPartner(identificador: String, password: String, onSuccess: (Tienda) -> Unit = {}) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorPartner.value = null
            repository.loginPartner(identificador, password)
                .onSuccess { tienda ->
                    _tiendaPartnerId.value = tienda.id
                    actualizarTiendaEnLista(tienda)
                    onSuccess(tienda)
                }
                .onFailure { _errorPartner.value = it.message }
            _isLoading.value = false
        }
    }

    fun loginPartnerConGoogle(
        correo: String,
        nombre: String,
        onRegistrado: (Tienda) -> Unit = {},
        onNoRegistrado: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorPartner.value = null
            repository.loginPartnerConGoogle(correo, nombre)
                .onSuccess { tiendaExistente ->
                    if (tiendaExistente != null) {
                        _tiendaPartnerId.value = tiendaExistente.id
                        actualizarTiendaEnLista(tiendaExistente)
                        onRegistrado(tiendaExistente)
                    } else {
                        onNoRegistrado()
                    }
                }
                .onFailure { _errorPartner.value = it.message }
            _isLoading.value = false
        }
    }

    fun registrarNegocioPartner(nuevaTienda: Tienda, onSuccess: (Tienda) -> Unit = {}) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorPartner.value = null
            repository.registrarTienda(nuevaTienda)
                .onSuccess { guardada ->
                    _tiendaPartnerId.value = guardada.id
                    actualizarTiendaEnLista(guardada)
                    onSuccess(guardada)
                }
                .onFailure { _errorPartner.value = it.message }
            _isLoading.value = false
        }
    }

    fun actualizarTienda(tienda: Tienda, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorPartner.value = null
            repository.actualizarTienda(tienda)
                .onSuccess { actualizada ->
                    actualizarTiendaEnLista(actualizada)
                    onSuccess()
                }
                .onFailure { _errorPartner.value = it.message }
            _isLoading.value = false
        }
    }

    fun cambiarEstadoRapido(tiendaId: String, nuevoEstado: String) {
        val actual = todasLasTiendas.find { it.id == tiendaId } ?: return
        actualizarTienda(actual.copy(estado = nuevoEstado, ultimaConfirmacion = "Actualizado ahora"))
    }

    fun guardarProducto(tiendaId: String, producto: Producto) {
        val actual = todasLasTiendas.find { it.id == tiendaId } ?: return
        val prodFinal = if (producto.id.isBlank()) {
            producto.copy(id = "prod-${System.currentTimeMillis() % 100000}")
        } else {
            producto
        }
        val existe = actual.productos.any { it.id == prodFinal.id }
        val listaNueva = if (existe) {
            actual.productos.map { if (it.id == prodFinal.id) prodFinal else it }
        } else {
            actual.productos + prodFinal
        }
        actualizarTienda(actual.copy(productos = listaNueva))
    }

    fun eliminarProducto(tiendaId: String, productoId: String) {
        val actual = todasLasTiendas.find { it.id == tiendaId } ?: return
        actualizarTienda(actual.copy(productos = actual.productos.filterNot { it.id == productoId }))
    }

    fun eliminarTienda(tiendaId: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _isLoading.value = true
            repository.eliminarTienda(tiendaId)
                .onSuccess {
                    todasLasTiendas = todasLasTiendas.filterNot { it.id == tiendaId }
                    if (_tiendaPartnerId.value == tiendaId) _tiendaPartnerId.value = null
                    recalcularListaVisible()
                    onSuccess()
                }
                .onFailure { _errorPartner.value = it.message }
            _isLoading.value = false
        }
    }

    fun solicitarRecuperacionPartner(correo: String, onCodigoEnviado: () -> Unit = {}) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorPartner.value = null
            _mensajeExito.value = null
            repository.solicitarRecuperacionPartner(correo)
                .onSuccess {
                    _mensajeExito.value = it
                    onCodigoEnviado()
                }
                .onFailure { _errorPartner.value = it.message }
            _isLoading.value = false
        }
    }

    fun restablecerPasswordPartner(
        correo: String,
        codigo: String,
        nuevaPassword: String,
        onRestablecido: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorPartner.value = null
            _mensajeExito.value = null
            repository.restablecerPasswordPartner(correo, codigo, nuevaPassword)
                .onSuccess {
                    _mensajeExito.value = it
                    onRestablecido()
                }
                .onFailure { _errorPartner.value = it.message }
            _isLoading.value = false
        }
    }

    private fun actualizarTiendaEnLista(tienda: Tienda) {
        val existe = todasLasTiendas.any { it.id == tienda.id }
        todasLasTiendas = if (existe) {
            todasLasTiendas.map { if (it.id == tienda.id) tienda else it }
        } else {
            todasLasTiendas + tienda
        }
        recalcularListaVisible()
    }

    fun setErrorPartner(mensaje: String?) {
        _errorPartner.value = mensaje
    }

    fun limpiarErrorPartner() {
        _errorPartner.value = null
    }

    fun limpiarMensajes() {
        _errorPartner.value = null
        _mensajeExito.value = null
    }
    fun subirImagen(
        imagenBase64: String,
        carpeta: String,
        onExito: (String) -> Unit,
        onError: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            repository.subirImagen(imagenBase64, carpeta)
                .onSuccess { url -> onExito(url) }
                .onFailure { err ->
                    _errorPartner.value = err.message
                    onError(err.message ?: "Error al subir imagen")
                }
            _isLoading.value = false
        }
    }


}