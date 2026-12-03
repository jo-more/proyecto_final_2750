package com.jmore.proyecto_final_2750.domain.repository

import com.jmore.proyecto_final_2750.domain.model.Usuario

interface AuthRepository {
    suspend fun login(identificador: String, password: String): Result<Usuario>
    suspend fun registrar(
        nombre: String,
        correo: String,
        password: String,
        telefono: String = "",
        rol: String = "CLIENTE",
        ruc: String = "",
        tiendaId: String = ""
    ): Result<Usuario>
}