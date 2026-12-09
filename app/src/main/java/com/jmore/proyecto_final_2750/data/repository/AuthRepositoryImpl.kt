package com.jmore.proyecto_final_2750.data.repository

import com.jmore.proyecto_final_2750.data.remote.api.AuthApiService
import com.jmore.proyecto_final_2750.data.remote.dto.GoogleAuthRequestDto
import com.jmore.proyecto_final_2750.data.remote.dto.LoginRequestDto
import com.jmore.proyecto_final_2750.data.remote.dto.RecuperarRequestDto
import com.jmore.proyecto_final_2750.data.remote.dto.RegistroRequestDto
import com.jmore.proyecto_final_2750.data.remote.dto.RestablecerRequestDto
import com.jmore.proyecto_final_2750.data.remote.dto.toDomain
import com.jmore.proyecto_final_2750.domain.model.Usuario
import com.jmore.proyecto_final_2750.domain.repository.AuthRepository
import org.json.JSONObject
import retrofit2.HttpException
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val api: AuthApiService
) : AuthRepository {

    private fun parsearError(e: Exception): String = when (e) {
        is HttpException -> {
            val raw = e.response()?.errorBody()?.string().orEmpty()
            try {
                JSONObject(raw).optString("message", "Error del servidor (${e.code()})")
            } catch (_: Exception) {
                "Error del servidor (${e.code()})"
            }
        }
        else -> e.message ?: "Error de conexión con AWS"
    }

    override suspend fun login(correo: String, password: String): Result<Usuario> = try {
        val resp = api.login(LoginRequestDto(correo.trim(), password.trim()))
        val user = resp.data?.toDomain()
        if (resp.success && user != null) Result.success(user)
        else Result.failure(Exception(resp.message ?: "Credenciales incorrectas"))
    } catch (e: Exception) {
        Result.failure(Exception(parsearError(e)))
    }

    override suspend fun registrar(
        nombre: String,
        correo: String,
        password: String,
        telefono: String
    ): Result<Usuario> = try {
        val resp = api.registrar(RegistroRequestDto(nombre.trim(), correo.trim(), password.trim(), telefono.trim()))
        val user = resp.data?.toDomain()
        if (resp.success && user != null) Result.success(user)
        else Result.failure(Exception(resp.message ?: "No se pudo registrar"))
    } catch (e: Exception) {
        Result.failure(Exception(parsearError(e)))
    }

    override suspend fun loginConGoogle(correo: String, nombre: String): Result<Usuario> = try {
        val resp = api.loginConGoogle(GoogleAuthRequestDto(correo.trim(), nombre.trim()))
        val user = resp.data?.toDomain()
        if (resp.success && user != null) Result.success(user)
        else Result.failure(Exception(resp.message ?: "No se pudo acceder con Google"))
    } catch (e: Exception) {
        Result.failure(Exception(parsearError(e)))
    }

    override suspend fun solicitarRecuperacion(correo: String): Result<String> = try {
        val resp = api.solicitarRecuperacion(RecuperarRequestDto(correo.trim()))
        if (resp.success) Result.success(resp.message ?: "Código enviado a tu correo")
        else Result.failure(Exception(resp.message ?: "No se pudo enviar el código"))
    } catch (e: Exception) {
        Result.failure(Exception(parsearError(e)))
    }

    override suspend fun restablecerPassword(
        correo: String,
        codigo: String,
        nuevaPassword: String
    ): Result<String> = try {
        val resp = api.restablecerPassword(RestablecerRequestDto(correo.trim(), codigo.trim(), nuevaPassword.trim()))
        if (resp.success) Result.success(resp.message ?: "Contraseña actualizada")
        else Result.failure(Exception(resp.message ?: "Código inválido o expirado"))
    } catch (e: Exception) {
        Result.failure(Exception(parsearError(e)))
    }
}