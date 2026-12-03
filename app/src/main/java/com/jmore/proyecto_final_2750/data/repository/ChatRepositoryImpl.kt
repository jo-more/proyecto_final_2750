package com.jmore.proyecto_final_2750.data.repository

import com.jmore.proyecto_final_2750.data.remote.api.ChatApiService
import com.jmore.proyecto_final_2750.data.remote.dto.EnviarMensajeRequestDto
import com.jmore.proyecto_final_2750.domain.model.Conversacion
import com.jmore.proyecto_final_2750.domain.repository.ChatRepository
import javax.inject.Inject

class ChatRepositoryImpl @Inject constructor(
    private val api: ChatApiService
) : ChatRepository {

    override suspend fun getChats(): Result<List<Conversacion>> = runCatching {
        val res = api.getChats()
        if (res.success) res.data.items.map { it.toDomain() }
        else throw Exception("No se pudieron cargar los mensajes")
    }

    override suspend fun getChatById(chatId: String): Result<Conversacion?> = runCatching {
        val res = api.getChatById(chatId)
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
}