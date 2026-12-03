package com.jmore.proyecto_final_2750.domain.repository

import com.jmore.proyecto_final_2750.domain.model.Conversacion

interface ChatRepository {
    suspend fun getChats(): Result<List<Conversacion>>
    suspend fun getChatById(chatId: String): Result<Conversacion?>
    suspend fun enviarMensaje(
        chatId: String = "",
        tiendaId: String = "",
        tiendaNombre: String = "",
        clienteId: String = "",
        clienteNombre: String = "",
        emisor: String,
        texto: String
    ): Result<Conversacion>
}