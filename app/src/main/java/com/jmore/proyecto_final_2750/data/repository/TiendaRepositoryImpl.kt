package com.jmore.proyecto_final_2750.data.repository

import com.jmore.proyecto_final_2750.data.remote.api.TiendaApiService
import com.jmore.proyecto_final_2750.data.remote.dto.toDto
import com.jmore.proyecto_final_2750.domain.model.Tienda
import com.jmore.proyecto_final_2750.domain.repository.TiendaRepository
import javax.inject.Inject

class TiendaRepositoryImpl @Inject constructor(
    private val apiTienda: TiendaApiService
) : TiendaRepository {

    override suspend fun getTiendas(): Result<List<Tienda>> = runCatching {
        val response = apiTienda.getTiendas()
        if (response.success) response.data.items.map { it.toDomain() }
        else throw Exception("No se pudo obtener la lista de tiendas")
    }

    override suspend fun getTiendaById(id: String): Result<Tienda> = runCatching {
        val response = apiTienda.getTiendaById(id)
        if (response.success) response.data.toDomain()
        else throw Exception("Tienda no encontrada")
    }

    override suspend fun crearTienda(tienda: Tienda): Result<Tienda> = runCatching {
        val response = apiTienda.crearTienda(tienda.toDto())
        if (response.success) response.data.toDomain()
        else throw Exception("No se pudo registrar la tienda")
    }

    override suspend fun actualizarTienda(tienda: Tienda): Result<Tienda> = runCatching {
        val response = apiTienda.actualizarTienda(tienda.id, tienda.toDto())
        if (response.success) response.data.toDomain()
        else throw Exception("No se pudo actualizar la tienda")
    }

    override suspend fun eliminarTienda(id: String): Result<Unit> = runCatching {
        val response = apiTienda.eliminarTienda(id)
        if (!response.isSuccessful) throw Exception("No se pudo eliminar la tienda")
    }
}