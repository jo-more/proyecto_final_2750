package com.jmore.proyecto_final_2750.data.remote.dto

data class ApiResponseDto<T>(
    val success: Boolean,
    val data: T,
    val timestamp: String?
)