package com.jmore.proyecto_final_2750.data.remote.api

import com.jmore.proyecto_final_2750.data.remote.dto.AccionChatRequestDto
import com.jmore.proyecto_final_2750.data.remote.dto.ApiResponseDto
import com.jmore.proyecto_final_2750.data.remote.dto.BasicResponseDto
import com.jmore.proyecto_final_2750.data.remote.dto.ChatsListDataDto
import com.jmore.proyecto_final_2750.data.remote.dto.EnviarMensajeRequestDto
import com.jmore.proyecto_final_2750.data.remote.dto.SingleChatResponseDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface ChatApiService {
    @GET("chats")
    suspend fun getChats(@Query("rol") rol: String? = null): ApiResponseDto<ChatsListDataDto>

    @GET("chats/{chatId}")
    suspend fun getChatById(
        @Path("chatId") chatId: String,
        @Query("rol") rol: String? = null
    ): SingleChatResponseDto

    @POST("chats/mensaje")
    suspend fun enviarMensaje(@Body request: EnviarMensajeRequestDto): SingleChatResponseDto

    @POST("chats/ocultar")
    suspend fun ocultarChat(@Body request: AccionChatRequestDto): BasicResponseDto

    @POST("chats/leido")
    suspend fun marcarLeido(@Body request: AccionChatRequestDto): BasicResponseDto
}