package com.jmore.proyecto_final_2750.domain.repository

import com.jmore.proyecto_final_2750.domain.model.Tienda

interface TiendaRepository {
    suspend fun getTiendas(): Result<List<Tienda>>
    suspend fun getTiendaById(id: String): Result<Tienda>
    suspend fun crearTienda(tienda: Tienda): Result<Tienda>
    suspend fun actualizarTienda(tienda: Tienda): Result<Tienda>
    suspend fun eliminarTienda(id: String): Result<Unit>
}