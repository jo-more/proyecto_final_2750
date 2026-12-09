package com.jmore.proyecto_final_2750.data.repository

import com.jmore.proyecto_final_2750.data.remote.api.ChatApiService
import com.jmore.proyecto_final_2750.data.remote.dto.AccionChatRequestDto
import com.jmore.proyecto_final_2750.data.remote.dto.EnviarMensajeRequestDto
import com.jmore.proyecto_final_2750.domain.model.Conversacion
import com.jmore.proyecto_final_2750.domain.repository.ChatRepository
import javax.inject.Inject

class ChatRepositoryImpl @Inject constructor(
    private val api: ChatApiService
) : ChatRepository {

    override suspend fun getChats(rol: String?): Result<List<Conversacion>> = runCatching {
        val res = api.getChats(rol)
        if (res.success) res.data.items.map { it.toDomain() }
        else throw Exception("No se pudieron cargar los mensajes")
    }

    override suspend fun getChatById(chatId: String, rol: String?): Result<Conversacion?> = runCatching {
        val res = api.getChatById(chatId, rol)
        if (res.success) res.data?.toDomain()
        else throw Exception("Error al consultar conversación")
    }

    override suspend fun enviarMensaje(
        chatId: String,
        tiendaId: String,
        tiendaNombre: String,
        clienteId: String,
        clienteNombre: String,
        emisor: String,
        texto: String
    ): Result<Conversacion> = runCatching {
        val res = api.enviarMensaje(
            EnviarMensajeRequestDto(
                chatId = chatId,
                tiendaId = tiendaId,
                tiendaNombre = tiendaNombre,
                clienteId = clienteId,
                clienteNombre = clienteNombre,
                emisor = emisor,
                texto = texto
            )
        )
        if (res.success && res.data != null) res.data.toDomain()
        else throw Exception("No se pudo enviar el mensaje")
    }

    override suspend fun ocultarChat(chatId: String, rol: String): Result<Unit> = runCatching {
        val res = api.ocultarChat(AccionChatRequestDto(chatId = chatId, rol = rol))
        if (!res.success) throw Exception(res.message ?: "No se pudo eliminar el chat")
    }

    override suspend fun marcarLeido(chatId: String, rol: String): Result<Unit> = runCatching {
        val res = api.marcarLeido(AccionChatRequestDto(chatId = chatId, rol = rol))
        if (!res.success) throw Exception(res.message ?: "No se pudo marcar como leído")
    }
}