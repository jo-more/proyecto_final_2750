package com.jmore.proyecto_final_2750.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jmore.proyecto_final_2750.data.local.SessionManager
import com.jmore.proyecto_final_2750.domain.model.Tienda
import com.jmore.proyecto_final_2750.domain.model.Usuario
import com.jmore.proyecto_final_2750.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val repository: AuthRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _usuarioActual = MutableStateFlow<Usuario?>(sessionManager.obtenerSesion())
    val usuarioActual: StateFlow<Usuario?> = _usuarioActual.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorAuth = MutableStateFlow<String?>(null)
    val errorAuth: StateFlow<String?> = _errorAuth.asStateFlow()

    private val _mensajeExito = MutableStateFlow<String?>(null)
    val mensajeExito: StateFlow<String?> = _mensajeExito.asStateFlow()

    fun iniciarSesion(correo: String, clave: String, onSuccess: (Usuario) -> Unit = {}) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorAuth.value = null
            repository.login(correo, clave)
                .onSuccess { user ->
                    sessionManager.guardarSesion(user)
                    _usuarioActual.value = user
                    onSuccess(user)
                }
                .onFailure { _errorAuth.value = it.message }
            _isLoading.value = false
        }
    }

    fun registrarCliente(
        nombre: String,
        correo: String,
        clave: String,
        telefono: String = "",
        onSuccess: (Usuario) -> Unit = {}
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorAuth.value = null
            repository.registrar(nombre, correo, clave, telefono)
                .onSuccess { user ->
                    sessionManager.guardarSesion(user)
                    _usuarioActual.value = user
                    onSuccess(user)
                }
                .onFailure { _errorAuth.value = it.message }
            _isLoading.value = false
        }
    }

    fun loginConGoogle(correo: String, nombre: String, onSuccess: (Usuario) -> Unit = {}) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorAuth.value = null
            repository.loginConGoogle(correo, nombre)
                .onSuccess { user ->
                    sessionManager.guardarSesion(user)
                    _usuarioActual.value = user
                    onSuccess(user)
                }
                .onFailure { _errorAuth.value = it.message }
            _isLoading.value = false
        }
    }

    fun continuarComoInvitado(onSuccess: () -> Unit = {}) {
        val invitado = Usuario(
            id = "guest",
            nombre = "Invitado Nocturno",
            correo = "",
            rol = "CLIENTE",
            esInvitado = true
        )
        sessionManager.guardarSesion(invitado)
        _usuarioActual.value = invitado
        onSuccess()
    }

    fun guardarSesionPartnerLocal(tienda: Tienda) {
        val partnerUser = Usuario(
            id = tienda.id,
            nombre = tienda.duenoNombre.ifBlank { tienda.nombre },
            correo = tienda.correo,
            telefono = tienda.telefono,
            rol = "PARTNER",
            ruc = tienda.ruc,
            tiendaId = tienda.id,
            esInvitado = false
        )
        sessionManager.guardarSesion(partnerUser)
        _usuarioActual.value = partnerUser
    }

    fun solicitarRecuperacion(correo: String, onCodigoEnviado: () -> Unit = {}) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorAuth.value = null
            _mensajeExito.value = null
            repository.solicitarRecuperacion(correo)
                .onSuccess {
                    _mensajeExito.value = it
                    onCodigoEnviado()
                }
                .onFailure { _errorAuth.value = it.message }
            _isLoading.value = false
        }
    }

    fun restablecerPassword(
        correo: String,
        codigo: String,
        nuevaPassword: String,
        onRestablecido: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorAuth.value = null
            _mensajeExito.value = null
            repository.restablecerPassword(correo, codigo, nuevaPassword)
                .onSuccess {
                    _mensajeExito.value = it
                    onRestablecido()
                }
                .onFailure { _errorAuth.value = it.message }
            _isLoading.value = false
        }
    }

    fun cerrarSesion(onComplete: () -> Unit = {}) {
        sessionManager.cerrarSesion()
        _usuarioActual.value = null
        onComplete()
    }

    fun setError(mensaje: String?) {
        _errorAuth.value = mensaje
    }

    fun limpiarError() {
        _errorAuth.value = null
    }

    fun limpiarMensajes() {
        _errorAuth.value = null
        _mensajeExito.value = null
    }
}