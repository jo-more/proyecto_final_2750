package com.jmore.proyecto_final_2750.data.remote.api

import com.jmore.proyecto_final_2750.data.remote.dto.ApiResponseDto
import com.jmore.proyecto_final_2750.data.remote.dto.ChatsListDataDto
import com.jmore.proyecto_final_2750.data.remote.dto.EnviarMensajeRequestDto
import com.jmore.proyecto_final_2750.data.remote.dto.SingleChatResponseDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface ChatApiService {
    @GET("chats")
    suspend fun getChats(): ApiResponseDto<ChatsListDataDto>

    @GET("chats/{chatId}")
    suspend fun getChatById(@Path("chatId") chatId: String): SingleChatResponseDto

    @POST("chats/mensaje")
    suspend fun enviarMensaje(@Body request: EnviarMensajeRequestDto): SingleChatResponseDto
}