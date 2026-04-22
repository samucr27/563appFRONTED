package com.example.a563app.repository

import com.example.a563app.model.Equipo
import com.example.a563app.service.RetrofitClient


class EquipoRepository {

    private val service = RetrofitClient.equipoService

    suspend fun getAll(): Result<List<Equipo>> = runCatching {
        val response = service.getAll()
        response.body() ?: error("Respuesta vacía")
    }

    suspend fun getById(id: Int): Result<Equipo> = runCatching {
        val response = service.getById(id)
        response.body() ?: error("Equipo no encontrado")
    }

    suspend fun create(equipo: Equipo): Result<Equipo> = runCatching {
        val response = service.create(equipo)
        response.body() ?: error("Error al crear equipo")
    }

    suspend fun update(id: Int, equipo: Equipo): Result<Equipo> = runCatching {
        val response = service.update(id, equipo)
        response.body() ?: error("Error al actualizar equipo")
    }

    suspend fun delete(id: Int): Result<Unit> = runCatching {
        service.delete(id)
        Unit
    }
}
