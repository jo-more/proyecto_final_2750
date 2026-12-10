package com.jmore.proyecto_final_2750.data.remote.api

import com.jmore.proyecto_final_2750.data.remote.dto.BasicResponseDto
import com.jmore.proyecto_final_2750.data.remote.dto.GoogleAuthRequestDto
import com.jmore.proyecto_final_2750.data.remote.dto.PartnerGoogleResponseDto
import com.jmore.proyecto_final_2750.data.remote.dto.PartnerLoginRequestDto
import com.jmore.proyecto_final_2750.data.remote.dto.RecuperarRequestDto
import com.jmore.proyecto_final_2750.data.remote.dto.RestablecerRequestDto
import com.jmore.proyecto_final_2750.data.remote.dto.SingleTiendaResponseDto
import com.jmore.proyecto_final_2750.data.remote.dto.TiendaDto
import com.jmore.proyecto_final_2750.data.remote.dto.TiendasListResponseDto
import com.jmore.proyecto_final_2750.data.remote.dto.UploadImagenRequestDto
import com.jmore.proyecto_final_2750.data.remote.dto.UploadImagenResponseDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface TiendaApiService {
    @GET("tiendas")
    suspend fun getTiendas(): TiendasListResponseDto

    @POST("tiendas")
    suspend fun registrarTienda(@Body tienda: TiendaDto): SingleTiendaResponseDto

    @PUT("tiendas/{id}")
    suspend fun actualizarTienda(@Path("id") id: String, @Body tienda: TiendaDto): SingleTiendaResponseDto

    @DELETE("tiendas/{id}")
    suspend fun eliminarTienda(@Path("id") id: String): BasicResponseDto

    @POST("tiendas/login")
    suspend fun loginPartner(@Body request: PartnerLoginRequestDto): SingleTiendaResponseDto

    @POST("tiendas/google")
    suspend fun loginPartnerConGoogle(@Body request: GoogleAuthRequestDto): PartnerGoogleResponseDto

    @POST("tiendas/recuperar")
    suspend fun solicitarRecuperacionPartner(@Body request: RecuperarRequestDto): BasicResponseDto

    @POST("tiendas/restablecer")
    suspend fun restablecerPasswordPartner(@Body request: RestablecerRequestDto): BasicResponseDto

    @POST("tiendas/upload")
    suspend fun subirImagen(@Body request: UploadImagenRequestDto): UploadImagenResponseDto
}