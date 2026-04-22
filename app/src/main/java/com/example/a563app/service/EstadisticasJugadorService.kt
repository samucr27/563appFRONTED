package com.example.a563app.service

import com.example.a563app.model.EstadisticasJugador
import retrofit2.Response
import retrofit2.http.*

interface EstadisticasJugadorService {

    @GET("api/estadisticas")
    suspend fun getAll(): Response<List<EstadisticasJugador>>

    @GET("api/estadisticas/{id}")
    suspend fun getById(@Path("id") id: Int): Response<EstadisticasJugador>

    @POST("api/estadisticas")
    suspend fun create(@Body estadisticas: EstadisticasJugador): Response<EstadisticasJugador>

    @PUT("api/estadisticas/{id}")
    suspend fun update(@Path("id") id: Int, @Body estadisticas: EstadisticasJugador): Response<EstadisticasJugador>

    @DELETE("api/estadisticas/{id}")
    suspend fun delete(@Path("id") id: Int): Response<Void>
}
