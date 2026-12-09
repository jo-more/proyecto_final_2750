package com.jmore.proyecto_final_2750.domain.repository

import com.jmore.proyecto_final_2750.domain.model.Conversacion

interface ChatRepository {
    suspend fun getChats(rol: String? = null): Result<List<Conversacion>>
    suspend fun getChatById(chatId: String, rol: String? = null): Result<Conversacion?>
    suspend fun enviarMensaje(
        chatId: String = "",
        tiendaId: String = "",
        tiendaNombre: String = "",
        clienteId: String = "",
        clienteNombre: String = "",
        emisor: String,
        texto: String
    ): Result<Conversacion>
    suspend fun ocultarChat(chatId: String, rol: String): Result<Unit>
    suspend fun marcarLeido(chatId: String, rol: String): Result<Unit>
}