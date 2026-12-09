package com.jmore.proyecto_final_2750.data.remote.dto

import com.jmore.proyecto_final_2750.domain.model.Conversacion
import com.jmore.proyecto_final_2750.domain.model.MensajeItem

data class MensajeItemDto(
    val emisor: String?,
    val texto: String?,
    val hora: String?
) {
    fun toDomain() = MensajeItem(
        emisor = emisor ?: "CLIENTE",
        texto = texto.orEmpty(),
        hora = hora.orEmpty()
    )
}

data class ConversacionDto(
    val chatId: String?,
    val tiendaId: String?,
    val tiendaNombre: String?,
    val clienteId: String?,
    val clienteNombre: String?,
    val distancia: String?,
    val enCamino: Boolean?,
    val noLeidosPartner: Int?,
    val noLeidosCliente: Int? = 0,
    val ultimoMensaje: String?,
    val hora: String?,
    val mensajes: List<MensajeItemDto>?
) {
    fun toDomain() = Conversacion(
        chatId = chatId.orEmpty(),
        tiendaId = tiendaId.orEmpty(),
        tiendaNombre = tiendaNombre.orEmpty(),
        clienteId = clienteId.orEmpty(),
        clienteNombre = clienteNombre.orEmpty(),
        distancia = distancia ?: "A 350m",
        enCamino = enCamino ?: false,
        noLeidosPartner = noLeidosPartner ?: 0,
        noLeidosCliente = noLeidosCliente ?: 0,
        ultimoMensaje = ultimoMensaje.orEmpty(),
        hora = hora.orEmpty(),
        mensajes = mensajes?.map { it.toDomain() } ?: emptyList()
    )
}

data class ChatsListDataDto(
    val items: List<ConversacionDto>
)

data class EnviarMensajeRequestDto(
    val chatId: String = "",
    val tiendaId: String = "",
    val tiendaNombre: String = "",
    val clienteId: String = "",
    val clienteNombre: String = "",
    val emisor: String,
    val texto: String
)

data class AccionChatRequestDto(
    val chatId: String,
    val rol: String
)

data class SingleChatResponseDto(
    val success: Boolean,
    val data: ConversacionDto?
)