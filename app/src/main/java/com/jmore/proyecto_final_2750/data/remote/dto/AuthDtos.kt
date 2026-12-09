package com.jmore.proyecto_final_2750.data.remote.dto

import com.google.gson.annotations.SerializedName
import com.jmore.proyecto_final_2750.domain.model.Usuario

data class LoginRequestDto(
    @SerializedName("correo") val correo: String,
    @SerializedName("password") val password: String
)

data class RegistroRequestDto(
    @SerializedName("nombre") val nombre: String,
    @SerializedName("correo") val correo: String,
    @SerializedName("password") val password: String,
    @SerializedName("telefono") val telefono: String = ""
)

data class GoogleAuthRequestDto(
    @SerializedName("correo") val correo: String,
    @SerializedName("nombre") val nombre: String
)

data class RecuperarRequestDto(
    @SerializedName("correo") val correo: String
)

data class RestablecerRequestDto(
    @SerializedName("correo") val correo: String,
    @SerializedName("codigo") val codigo: String,
    @SerializedName("nuevaPassword") val nuevaPassword: String
)

data class AuthResponseDto(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("message") val message: String? = null,
    @SerializedName("data") val data: UsuarioDto? = null
)

data class BasicResponseDto(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("message") val message: String? = null
)

data class UsuarioDto(
    @SerializedName("id") val id: String = "",
    @SerializedName("nombre") val nombre: String = "",
    @SerializedName("correo") val correo: String = "",
    @SerializedName("telefono") val telefono: String? = "",
    @SerializedName("rol") val rol: String? = "CLIENTE"
)

fun UsuarioDto.toDomain(): Usuario = Usuario(
    id = id,
    nombre = nombre,
    correo = correo,
    telefono = telefono.orEmpty(),
    rol = rol.orEmpty().ifBlank { "CLIENTE" }
)