package com.jmore.proyecto_final_2750.domain.usecase

import com.jmore.proyecto_final_2750.domain.model.Tienda
import com.jmore.proyecto_final_2750.domain.repository.TiendaRepository
import javax.inject.Inject

class GetTiendasUseCase @Inject constructor(
    private val repository: TiendaRepository
) {
    suspend operator fun invoke(): Result<List<Tienda>> = repository.getTiendas()
}

class CrearTiendaUseCase @Inject constructor(
    private val repository: TiendaRepository
) {
    suspend operator fun invoke(tienda: Tienda): Result<Tienda> = repository.registrarTienda(tienda)
}

class ActualizarTiendaUseCase @Inject constructor(
    private val repository: TiendaRepository
) {
    suspend operator fun invoke(tienda: Tienda): Result<Tienda> = repository.actualizarTienda(tienda)
}

class EliminarTiendaUseCase @Inject constructor(
    private val repository: TiendaRepository
) {
    suspend operator fun invoke(id: String): Result<Unit> = repository.eliminarTienda(id)
}