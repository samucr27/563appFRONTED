package com.example.a563app.repository

import com.example.a563app.model.Entrenador
import com.example.a563app.service.RetrofitClient


class EntrenadorRepository {

    private val service = RetrofitClient.entrenadorService

    suspend fun getAll(): Result<List<Entrenador>> = runCatching {
        service.getAll().body() ?: error("Respuesta vacía")
    }

    suspend fun getById(id: Int): Result<Entrenador> = runCatching {
        service.getById(id).body() ?: error("Entrenador no encontrado")
    }

    suspend fun create(entrenador: Entrenador): Result<Entrenador> = runCatching {
        service.create(entrenador).body() ?: error("Error al crear entrenador")
    }

    suspend fun update(id: Int, entrenador: Entrenador): Result<Entrenador> = runCatching {
        service.update(id, entrenador).body() ?: error("Error al actualizar entrenador")
    }

    suspend fun delete(id: Int): Result<Unit> = runCatching {
        service.delete(id)
        Unit
    }
}
