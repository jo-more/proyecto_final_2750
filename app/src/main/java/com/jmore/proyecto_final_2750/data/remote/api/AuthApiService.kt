package com.jmore.proyecto_final_2750.data.remote.api

import com.jmore.proyecto_final_2750.data.remote.dto.AuthResponseDto
import com.jmore.proyecto_final_2750.data.remote.dto.LoginRequestDto
import com.jmore.proyecto_final_2750.data.remote.dto.RegistroRequestDto
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApiService {
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequestDto): AuthResponseDto

    @POST("auth/registro")
    suspend fun registro(@Body request: RegistroRequestDto): AuthResponseDto
}