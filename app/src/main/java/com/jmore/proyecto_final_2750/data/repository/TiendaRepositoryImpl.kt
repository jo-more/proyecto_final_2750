package com.jmore.proyecto_final_2750.data.repository

import com.jmore.proyecto_final_2750.data.remote.api.TiendaApiService
import com.jmore.proyecto_final_2750.data.remote.dto.GoogleAuthRequestDto
import com.jmore.proyecto_final_2750.data.remote.dto.PartnerLoginRequestDto
import com.jmore.proyecto_final_2750.data.remote.dto.RecuperarRequestDto
import com.jmore.proyecto_final_2750.data.remote.dto.RestablecerRequestDto
import com.jmore.proyecto_final_2750.data.remote.dto.UploadImagenRequestDto
import com.jmore.proyecto_final_2750.data.remote.dto.toDomain
import com.jmore.proyecto_final_2750.data.remote.dto.toDto
import com.jmore.proyecto_final_2750.domain.model.Tienda
import com.jmore.proyecto_final_2750.domain.repository.TiendaRepository
import org.json.JSONObject
import retrofit2.HttpException
import javax.inject.Inject

class TiendaRepositoryImpl @Inject constructor(
    private val apiTienda: TiendaApiService
) : TiendaRepository {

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

    override suspend fun subirImagen(imagenBase64: String, carpeta: String): Result<String> {
        return try {
            val resp = apiTienda.subirImagen(UploadImagenRequestDto(imagenBase64, carpeta))
            if (resp.success && !resp.url.isNullOrBlank()) {
                Result.success(resp.url)
            } else {
                Result.failure(Exception(resp.message ?: "No se pudo subir la imagen"))
            }
        } catch (e: Exception) {
            Result.failure(Exception(parsearError(e)))
        }
    }



    override suspend fun getTiendas(): Result<List<Tienda>> = try {
        val resp = apiTienda.getTiendas()
        val lista = resp.data?.items.orEmpty().map { it.toDomain() }
        Result.success(lista)
    } catch (e: Exception) {
        Result.failure(Exception(parsearError(e)))
    }

    override suspend fun registrarTienda(tienda: Tienda): Result<Tienda> = try {
        val resp = apiTienda.registrarTienda(tienda.toDto())
        val creada = resp.data?.toDomain()
        if (resp.success && creada != null) Result.success(creada)
        else Result.failure(Exception(resp.message ?: "No se pudo registrar el negocio"))
    } catch (e: Exception) {
        Result.failure(Exception(parsearError(e)))
    }

    override suspend fun actualizarTienda(tienda: Tienda): Result<Tienda> = try {
        val resp = apiTienda.actualizarTienda(tienda.id, tienda.toDto())
        val actualizada = resp.data?.toDomain() ?: tienda
        if (resp.success) Result.success(actualizada)
        else Result.failure(Exception(resp.message ?: "No se pudo actualizar"))
    } catch (e: Exception) {
        Result.failure(Exception(parsearError(e)))
    }

    override suspend fun eliminarTienda(id: String): Result<Unit> = try {
        val resp = apiTienda.eliminarTienda(id)
        if (resp.success) Result.success(Unit)
        else Result.failure(Exception(resp.message ?: "No se pudo eliminar"))
    } catch (e: Exception) {
        Result.failure(Exception(parsearError(e)))
    }

    override suspend fun loginPartner(identificador: String, password: String): Result<Tienda> = try {
        val resp = apiTienda.loginPartner(PartnerLoginRequestDto(correo = identificador.trim(), password = password.trim()))
        val tienda = resp.data?.toDomain()
        if (resp.success && tienda != null) Result.success(tienda)
        else Result.failure(Exception(resp.message ?: "Credenciales incorrectas"))
    } catch (e: Exception) {
        Result.failure(Exception(parsearError(e)))
    }

    override suspend fun loginPartnerConGoogle(correo: String, nombre: String): Result<Tienda?> = try {
        val resp = apiTienda.loginPartnerConGoogle(GoogleAuthRequestDto(correo.trim(), nombre.trim()))
        if (resp.success) {
            Result.success(if (resp.registrado) resp.data?.toDomain() else null)
        } else {
            Result.failure(Exception(resp.message ?: "Error al validar cuenta Google"))
        }
    } catch (e: Exception) {
        Result.failure(Exception(parsearError(e)))
    }

    override suspend fun solicitarRecuperacionPartner(correo: String): Result<String> = try {
        val resp = apiTienda.solicitarRecuperacionPartner(RecuperarRequestDto(correo.trim()))
        if (resp.success) Result.success(resp.message ?: "Código enviado a tu correo")
        else Result.failure(Exception(resp.message ?: "No se pudo enviar el código"))
    } catch (e: Exception) {
        Result.failure(Exception(parsearError(e)))
    }

    override suspend fun restablecerPasswordPartner(
        correo: String,
        codigo: String,
        nuevaPassword: String
    ): Result<String> = try {
        val resp = apiTienda.restablecerPasswordPartner(RestablecerRequestDto(correo.trim(), codigo.trim(), nuevaPassword.trim()))
        if (resp.success) Result.success(resp.message ?: "Contraseña actualizada")
        else Result.failure(Exception(resp.message ?: "Código inválido o expirado"))
    } catch (e: Exception) {
        Result.failure(Exception(parsearError(e)))
    }
}