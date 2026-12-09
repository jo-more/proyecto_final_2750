package com.jmore.proyecto_final_2750.data.remote.api

import com.jmore.proyecto_final_2750.data.remote.dto.AuthResponseDto
import com.jmore.proyecto_final_2750.data.remote.dto.BasicResponseDto
import com.jmore.proyecto_final_2750.data.remote.dto.GoogleAuthRequestDto
import com.jmore.proyecto_final_2750.data.remote.dto.LoginRequestDto
import com.jmore.proyecto_final_2750.data.remote.dto.RecuperarRequestDto
import com.jmore.proyecto_final_2750.data.remote.dto.RegistroRequestDto
import com.jmore.proyecto_final_2750.data.remote.dto.RestablecerRequestDto
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApiService {
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequestDto): AuthResponseDto

    @POST("auth/registro")
    suspend fun registrar(@Body request: RegistroRequestDto): AuthResponseDto

    @POST("usuarios/google")
    suspend fun loginConGoogle(@Body request: GoogleAuthRequestDto): AuthResponseDto

    @POST("usuarios/recuperar")
    suspend fun solicitarRecuperacion(@Body request: RecuperarRequestDto): BasicResponseDto

    @POST("usuarios/restablecer")
    suspend fun restablecerPassword(@Body request: RestablecerRequestDto): BasicResponseDto
}