package com.jmore.proyecto_final_2750.data.repository

import com.jmore.proyecto_final_2750.data.remote.api.AuthApiService
import com.jmore.proyecto_final_2750.data.remote.dto.LoginRequestDto
import com.jmore.proyecto_final_2750.data.remote.dto.RegistroRequestDto
import com.jmore.proyecto_final_2750.domain.model.Usuario
import com.jmore.proyecto_final_2750.domain.repository.AuthRepository
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val api: AuthApiService
) : AuthRepository {

    override suspend fun login(identificador: String, password: String): Result<Usuario> = runCatching {
        val response = api.login(LoginRequestDto(identificador, password))
        if (response.success && response.data != null) {
            response.data.toDomain()
        } else {
            throw Exception(response.message ?: "No se pudo iniciar sesión")
        }
    }

    override suspend fun registrar(
        nombre: String,
        correo: String,
        password: String,
        telefono: String,
        rol: String,
        ruc: String,
        tiendaId: String
    ): Result<Usuario> = runCatching {
        val response = api.registro(
            RegistroRequestDto(
                nombre = nombre,
                correo = correo,
                password = password,
                telefono = telefono,
                rol = rol,
                ruc = ruc,
                tiendaId = tiendaId
            )
        )
        if (response.success && response.data != null) {
            response.data.toDomain()
        } else {
            throw Exception(response.message ?: "No se pudo crear la cuenta")
        }
    }
}