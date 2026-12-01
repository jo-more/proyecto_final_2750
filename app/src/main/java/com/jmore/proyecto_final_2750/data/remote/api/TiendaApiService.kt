package com.jmore.proyecto_final_2750.data.remote.api

import com.jmore.proyecto_final_2750.data.remote.dto.ApiResponseDto
import com.jmore.proyecto_final_2750.data.remote.dto.TiendaDto
import com.jmore.proyecto_final_2750.data.remote.dto.TiendasDataDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface TiendaApiService {

    @GET("tiendas")
    suspend fun getTiendas(): ApiResponseDto<TiendasDataDto>

    @GET("tiendas/{id}")
    suspend fun getTiendaById(@Path("id") id: String): ApiResponseDto<TiendaDto>

    @POST("tiendas")
    suspend fun crearTienda(@Body tienda: TiendaDto): ApiResponseDto<TiendaDto>

    @PUT("tiendas/{id}")
    suspend fun actualizarTienda(
        @Path("id") id: String,
        @Body tienda: TiendaDto
    ): ApiResponseDto<TiendaDto>

    @DELETE("tiendas/{id}")
    suspend fun eliminarTienda(@Path("id") id: String): Response<Unit>
}