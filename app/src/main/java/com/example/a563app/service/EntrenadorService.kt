package com.example.a563app.service

import com.example.a563app.model.Entrenador
import retrofit2.Response
import retrofit2.http.*

interface EntrenadorService {

    @GET("api/entrenadores")
    suspend fun getAll(): Response<List<Entrenador>>

    @GET("api/entrenadores/{id}")
    suspend fun getById(@Path("id") id: Int): Response<Entrenador>

    @POST("api/entrenadores")
    suspend fun create(@Body entrenador: Entrenador): Response<Entrenador>

    @PUT("api/entrenadores/{id}")
    suspend fun update(@Path("id") id: Int, @Body entrenador: Entrenador): Response<Entrenador>

    @DELETE("api/entrenadores/{id}")
    suspend fun delete(@Path("id") id: Int): Response<Void>
}
