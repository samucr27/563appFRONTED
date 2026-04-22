package com.example.a563app.repository

import com.example.a563app.model.EstadisticasJugador
import com.example.a563app.service.RetrofitClient


class EstadisticasJugadorRepository {

    private val service = RetrofitClient.estadisticasService

    suspend fun getAll(): Result<List<EstadisticasJugador>> = runCatching {
        service.getAll().body() ?: error("Respuesta vacía")
    }

    suspend fun getById(id: Int): Result<EstadisticasJugador> = runCatching {
        service.getById(id).body() ?: error("Estadística no encontrada")
    }

    suspend fun create(estadisticas: EstadisticasJugador): Result<EstadisticasJugador> = runCatching {
        service.create(estadisticas).body() ?: error("Error al crear estadística")
    }

    suspend fun update(id: Int, estadisticas: EstadisticasJugador): Result<EstadisticasJugador> = runCatching {
        service.update(id, estadisticas).body() ?: error("Error al actualizar estadística")
    }

    suspend fun delete(id: Int): Result<Unit> = runCatching {
        service.delete(id)
        Unit
    }
}
