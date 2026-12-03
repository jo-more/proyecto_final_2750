package com.jmore.proyecto_final_2750.di

import com.jmore.proyecto_final_2750.data.remote.api.AuthApiService
import com.jmore.proyecto_final_2750.data.remote.api.ChatApiService
import com.jmore.proyecto_final_2750.data.remote.api.TiendaApiService
import com.jmore.proyecto_final_2750.data.repository.AuthRepositoryImpl
import com.jmore.proyecto_final_2750.data.repository.ChatRepositoryImpl
import com.jmore.proyecto_final_2750.data.repository.TiendaRepositoryImpl
import com.jmore.proyecto_final_2750.domain.repository.AuthRepository
import com.jmore.proyecto_final_2750.domain.repository.ChatRepository
import com.jmore.proyecto_final_2750.domain.repository.TiendaRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    private const val TIENDAS_BASE_URL = "https://l8uilb7v2c.execute-api.us-east-1.amazonaws.com/"
    private const val AUTH_BASE_URL = "https://k7b6su0uzl.execute-api.us-east-1.amazonaws.com/"

    private const val CHATS_BASE_URL = "https://t53h6jh7j4.execute-api.us-east-1.amazonaws.com/"
    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            })
            .build()
    }

    @Provides
    @Singleton
    @TiendasRetrofit
    fun provideTiendasRetrofit(okHttpClient: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl(TIENDAS_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Provides
    @Singleton
    @AuthRetrofit
    fun provideAuthRetrofit(okHttpClient: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl(AUTH_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Provides
    @Singleton
    fun provideTiendaApiService(@TiendasRetrofit retrofit: Retrofit): TiendaApiService {
        return retrofit.create(TiendaApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideTiendaRepository(tiendaApi: TiendaApiService): TiendaRepository {
        return TiendaRepositoryImpl(apiTienda = tiendaApi)
    }

    @Provides
    @Singleton
    fun provideAuthApiService(@AuthRetrofit retrofit: Retrofit): AuthApiService {
        return retrofit.create(AuthApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideAuthRepository(authApi: AuthApiService): AuthRepository {
        return AuthRepositoryImpl(api = authApi)
    }


    @Provides
    @Singleton
    @ChatsRetrofit
    fun provideChatsRetrofit(okHttpClient: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl(CHATS_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Provides
    @Singleton
    fun provideChatApiService(@ChatsRetrofit retrofit: Retrofit): ChatApiService {
        return retrofit.create(ChatApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideChatRepository(chatApi: ChatApiService): ChatRepository {
        return ChatRepositoryImpl(api = chatApi)
    }


}