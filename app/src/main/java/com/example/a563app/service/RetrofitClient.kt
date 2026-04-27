package com.example.a563app.service

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    private const val BASE_URL = "https://five63appbackend.onrender.com/"
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val httpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(httpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val equipoService: EquipoService by lazy { retrofit.create(EquipoService::class.java) }
    val jugadorService: JugadorService by lazy { retrofit.create(JugadorService::class.java) }
    val entrenadorService: EntrenadorService by lazy { retrofit.create(EntrenadorService::class.java) }
    val partidoService: PartidoService by lazy { retrofit.create(PartidoService::class.java) }
    val estadisticasService: EstadisticasJugadorService by lazy { retrofit.create(EstadisticasJugadorService::class.java) }
}