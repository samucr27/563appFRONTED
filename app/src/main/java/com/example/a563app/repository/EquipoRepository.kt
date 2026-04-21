package com.example.app563.repository

import com.example.app563.model.Equipo
import com.example.app563.service.RetrofitClient

/**
 * REPOSITORY - EquipoRepository
 * Carpeta: app/src/main/java/com/example/app563/repository/
 *
 * Responsabilidad: Actúa como única fuente de verdad para los datos de Equipo.
 * Llama al Service (Retrofit) y retorna los resultados al ViewModel.
 * Aquí puedes agregar lógica de caché o base de datos local (Room) en el futuro.
 */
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
