package com.example.a563app.service

import com.example.a563app.model.Partido
import retrofit2.Response
import retrofit2.http.*

interface PartidoService {

    @GET("api/partidos")
    suspend fun getAll(): Response<List<Partido>>

    @GET("api/partidos/{id}")
    suspend fun getById(@Path("id") id: Int): Response<Partido>

    @POST("api/partidos")
    suspend fun create(@Body partido: Partido): Response<Partido>

    @PUT("api/partidos/{id}")
    suspend fun update(@Path("id") id: Int, @Body partido: Partido): Response<Partido>

    @DELETE("api/partidos/{id}")
    suspend fun delete(@Path("id") id: Int): Response<Void>

    @GET("api/partidos/goles/equipo/{idEquipo}")
    suspend fun getTotalGoles(@Path("idEquipo") idEquipo: Int): Response<Int>

    @GET("api/partidos/resultados")
    suspend fun getResultados(): Response<List<Map<String, Any>>>
}
