package com.jmore.proyecto_final_2750.domain.repository

import com.jmore.proyecto_final_2750.domain.model.Tienda

interface TiendaRepository {
    suspend fun getTiendas(): Result<List<Tienda>>
    suspend fun registrarTienda(tienda: Tienda): Result<Tienda>
    suspend fun actualizarTienda(tienda: Tienda): Result<Tienda>
    suspend fun eliminarTienda(id: String): Result<Unit>
    suspend fun loginPartner(identificador: String, password: String): Result<Tienda>
    suspend fun loginPartnerConGoogle(correo: String, nombre: String): Result<Tienda?>
    suspend fun solicitarRecuperacionPartner(correo: String): Result<String>
    suspend fun restablecerPasswordPartner(correo: String, codigo: String, nuevaPassword: String): Result<String>
    suspend fun subirImagen(imagenBase64: String, carpeta: String): Result<String>
}