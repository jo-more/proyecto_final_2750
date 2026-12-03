package com.jmore.proyecto_final_2750.domain.model

data class Usuario(
    val id: String = "",
    val nombre: String = "",
    val correo: String = "",
    val telefono: String = "",
    val rol: String = "CLIENTE", // CLIENTE o PARTNER
    val ruc: String = "",
    val tiendaId: String = "",
    val esInvitado: Boolean = false
)