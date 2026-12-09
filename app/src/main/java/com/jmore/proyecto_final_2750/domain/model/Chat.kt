package com.jmore.proyecto_final_2750.domain.model

data class MensajeItem(
    val emisor: String, // "CLIENTE" o "PARTNER"
    val texto: String,
    val hora: String
)

data class Conversacion(
    val chatId: String,
    val tiendaId: String,
    val tiendaNombre: String,
    val clienteId: String,
    val clienteNombre: String,
    val distancia: String = "A 350m",
    val enCamino: Boolean = false,
    val noLeidosPartner: Int = 0,
    val noLeidosCliente: Int = 0,
    val ultimoMensaje: String = "",
    val hora: String = "",
    val mensajes: List<MensajeItem> = emptyList()
)