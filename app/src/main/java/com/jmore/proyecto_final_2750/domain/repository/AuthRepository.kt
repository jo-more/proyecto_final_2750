package com.jmore.proyecto_final_2750.domain.repository

import com.jmore.proyecto_final_2750.domain.model.Usuario

interface AuthRepository {
    suspend fun login(correo: String, password: String): Result<Usuario>
    suspend fun registrar(nombre: String, correo: String, password: String, telefono: String = ""): Result<Usuario>
    suspend fun loginConGoogle(correo: String, nombre: String): Result<Usuario>
    suspend fun solicitarRecuperacion(correo: String): Result<String>
    suspend fun restablecerPassword(correo: String, codigo: String, nuevaPassword: String): Result<String>
}