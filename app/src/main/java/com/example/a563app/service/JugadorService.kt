package com.example.a563app.service

import com.example.a563app.model.Jugador
import retrofit2.Response
import retrofit2.http.*

interface JugadorService {

    @GET("api/jugadores")
    suspend fun getAll(): Response<List<Jugador>>

    @GET("api/jugadores/{id}")
    suspend fun getById(@Path("id") id: Int): Response<Jugador>

    @POST("api/jugadores")
    suspend fun create(@Body jugador: Jugador): Response<Jugador>

    @PUT("api/jugadores/{id}")
    suspend fun update(@Path("id") id: Int, @Body jugador: Jugador): Response<Jugador>

    @DELETE("api/jugadores/{id}")
    suspend fun delete(@Path("id") id: Int): Response<Void>

    @GET("api/jugadores/equipo/{idEquipo}")
    suspend fun getByEquipo(@Path("idEquipo") idEquipo: Int): Response<List<Jugador>>

    @GET("api/jugadores/goles/{cantidad}")
    suspend fun getConMasDeXGoles(@Path("cantidad") cantidad: Int): Response<List<Jugador>>
}
