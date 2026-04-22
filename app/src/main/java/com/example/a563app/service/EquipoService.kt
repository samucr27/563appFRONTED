package com.example.a563app.service

import com.example.a563app.model.Equipo
import retrofit2.Response
import retrofit2.http.*

interface EquipoService {

    @GET("api/equipos")
    suspend fun getAll(): Response<List<Equipo>>

    @GET("api/equipos/{id}")
    suspend fun getById(@Path("id") id: Int): Response<Equipo>

    @POST("api/equipos")
    suspend fun create(@Body equipo: Equipo): Response<Equipo>

    @PUT("api/equipos/{id}")
    suspend fun update(@Path("id") id: Int, @Body equipo: Equipo): Response<Equipo>

    @DELETE("api/equipos/{id}")
    suspend fun delete(@Path("id") id: Int): Response<Void>
}
