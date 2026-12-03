package com.jmore.proyecto_final_2750.data.remote.dto

import com.jmore.proyecto_final_2750.domain.model.Usuario

data class LoginRequestDto(
    val identificador: String,
    val password: String
)

data class RegistroRequestDto(
    val nombre: String,
    val correo: String,
    val password: String,
    val telefono: String = "",
    val rol: String = "CLIENTE",
    val ruc: String = "",
    val tiendaId: String = ""
)

data class UsuarioDto(
    val id: String?,
    val nombre: String?,
    val correo: String?,
    val telefono: String?,
    val rol: String?,
    val ruc: String?,
    val tiendaId: String?
) {
    fun toDomain() = Usuario(
        id = id.orEmpty(),
        nombre = nombre.orEmpty(),
        correo = correo.orEmpty(),
        telefono = telefono.orEmpty(),
        rol = rol ?: "CLIENTE",
        ruc = ruc.orEmpty(),
        tiendaId = tiendaId.orEmpty(),
        esInvitado = false
    )
}

data class AuthResponseDto(
    val success: Boolean,
    val message: String? = null,
    val data: UsuarioDto? = null,
    val timestamp: String? = null
)