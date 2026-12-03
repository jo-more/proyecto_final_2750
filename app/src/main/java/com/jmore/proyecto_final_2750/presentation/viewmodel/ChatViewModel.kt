package com.jmore.proyecto_final_2750.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jmore.proyecto_final_2750.domain.model.Conversacion
import com.jmore.proyecto_final_2750.domain.model.Tienda
import com.jmore.proyecto_final_2750.domain.repository.ChatRepository
import com.jmore.proyecto_final_2750.presentation.event.UiEvent
import com.jmore.proyecto_final_2750.presentation.event.UiEventBus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val chatRepository: ChatRepository,
    private val eventBus: UiEventBus
) : ViewModel() {

    private val _conversaciones = MutableStateFlow<List<Conversacion>>(emptyList())
    val conversaciones: StateFlow<List<Conversacion>> = _conversaciones.asStateFlow()

    private val _enviando = MutableStateFlow(false)
    val enviando: StateFlow<Boolean> = _enviando.asStateFlow()

    init {
        cargarChats()
    }

    fun cargarChats() {
        viewModelScope.launch {
            chatRepository.getChats()
                .onSuccess { lista -> _conversaciones.value = lista }
        }
    }

    fun enviarMensajeCliente(
        tienda: Tienda,
        clienteId: String,
        clienteNombre: String,
        texto: String
    ) {
        val limpio = texto.trim()
        if (limpio.isEmpty()) return
        val idClienteEfectivo = clienteId.ifBlank { "user-cliente-01" }
        val nombreEfectivo = clienteNombre.ifBlank { "Cliente" }
        val chatId = "${tienda.id}_$idClienteEfectivo"

        viewModelScope.launch {
            _enviando.value = true
            chatRepository.enviarMensaje(
                chatId = chatId,
                tiendaId = tienda.id,
                tiendaNombre = tienda.nombre,
                clienteId = idClienteEfectivo,
                clienteNombre = nombreEfectivo,
                emisor = "CLIENTE",
                texto = limpio
            ).onSuccess { actualizada ->
                actualizarListaLocal(actualizada)
            }.onFailure {
                eventBus.sendEvent(UiEvent.MostrarMensaje("No se pudo enviar el mensaje"))
            }
            _enviando.value = false
        }
    }

    fun enviarMensajePartner(
        chatId: String,
        texto: String
    ) {
        val limpio = texto.trim()
        if (limpio.isEmpty()) return

        viewModelScope.launch {
            _enviando.value = true
            chatRepository.enviarMensaje(
                chatId = chatId,
                emisor = "PARTNER",
                texto = limpio
            ).onSuccess { actualizada ->
                actualizarListaLocal(actualizada)
            }.onFailure {
                eventBus.sendEvent(UiEvent.MostrarMensaje("No se pudo enviar la respuesta"))
            }
            _enviando.value = false
        }
    }

    private fun actualizarListaLocal(actualizada: Conversacion) {
        _conversaciones.update { lista ->
            val existe = lista.any { it.chatId == actualizada.chatId }
            if (existe) lista.map { if (it.chatId == actualizada.chatId) actualizada else it }
            else listOf(actualizada) + lista
        }
    }
}