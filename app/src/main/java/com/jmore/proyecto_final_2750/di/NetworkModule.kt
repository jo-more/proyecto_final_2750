package com.jmore.proyecto_final_2750.di

import com.jmore.proyecto_final_2750.data.remote.api.TiendaApiService
import com.jmore.proyecto_final_2750.data.repository.TiendaRepositoryImpl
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
    fun provideTiendaApiService(@TiendasRetrofit retrofit: Retrofit): TiendaApiService {
        return retrofit.create(TiendaApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideTiendaRepository(tiendaApi: TiendaApiService): TiendaRepository {
        return TiendaRepositoryImpl(apiTienda = tiendaApi)
    }
}