package com.jmore.proyecto_final_2750.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jmore.proyecto_final_2750.data.local.SessionManager
import com.jmore.proyecto_final_2750.domain.model.Tienda
import com.jmore.proyecto_final_2750.domain.model.Usuario
import com.jmore.proyecto_final_2750.domain.repository.AuthRepository
import com.jmore.proyecto_final_2750.presentation.event.UiEvent
import com.jmore.proyecto_final_2750.presentation.event.UiEventBus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val sessionManager: SessionManager,
    private val eventBus: UiEventBus
) : ViewModel() {

    private val _usuarioActual = MutableStateFlow(sessionManager.obtenerSesion())
    val usuarioActual: StateFlow<Usuario?> = _usuarioActual.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorAuth = MutableStateFlow<String?>(null)
    val errorAuth: StateFlow<String?> = _errorAuth.asStateFlow()

    fun limpiarError() {
        _errorAuth.value = null
    }

    fun iniciarSesion(
        identificador: String,
        password: String,
        onExito: (Usuario) -> Unit
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorAuth.value = null
            authRepository.login(identificador.trim(), password.trim())
                .onSuccess { usuario ->
                    sessionManager.guardarSesion(usuario)
                    _usuarioActual.value = usuario
                    eventBus.sendEvent(UiEvent.MostrarMensaje("Bienvenido, ${usuario.nombre.substringBefore(" ")}"))
                    onExito(usuario)
                }
                .onFailure { error ->
                    _errorAuth.value = error.message ?: "No se pudo iniciar sesión"
                }
            _isLoading.value = false
        }
    }

    fun registrarCliente(
        nombre: String,
        correo: String,
        password: String,
        onExito: () -> Unit
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorAuth.value = null
            authRepository.registrar(
                nombre = nombre.trim(),
                correo = correo.trim(),
                password = password.trim(),
                rol = "CLIENTE"
            ).onSuccess { usuario ->
                sessionManager.guardarSesion(usuario)
                _usuarioActual.value = usuario
                eventBus.sendEvent(UiEvent.MostrarMensaje("Cuenta creada en AWS"))
                onExito()
            }.onFailure { error ->
                _errorAuth.value = error.message ?: "Error al crear la cuenta"
            }
            _isLoading.value = false
        }
    }

    fun continuarComoInvitado(onExito: () -> Unit) {
        val invitado = Usuario(
            id = "guest",
            nombre = "Invitado",
            correo = "Modo exploración",
            rol = "CLIENTE",
            esInvitado = true
        )
        sessionManager.guardarSesion(invitado)
        _usuarioActual.value = invitado
        onExito()
    }

    fun guardarSesionPartnerLocal(tienda: Tienda) {
        val partner = Usuario(
            id = "partner-${tienda.id}",
            nombre = tienda.duenoNombre.ifBlank { tienda.nombre },
            correo = "RUC ${tienda.ruc}",
            telefono = tienda.telefono,
            rol = "PARTNER",
            ruc = tienda.ruc,
            tiendaId = tienda.id,
            esInvitado = false
        )
        sessionManager.guardarSesion(partner)
        _usuarioActual.value = partner
    }

    fun cerrarSesion(onCerrado: () -> Unit) {
        sessionManager.cerrarSesion()
        _usuarioActual.value = null
        onCerrado()
    }
}