package com.example.app563.repository

import com.example.app563.model.Entrenador
import com.example.app563.service.RetrofitClient

/**
 * REPOSITORY - EntrenadorRepository
 * Carpeta: app/src/main/java/com/example/app563/repository/
 *
 * Responsabilidad: Fuente de verdad para los datos de Entrenador.
 * Abstrae la capa de red del ViewModel: si en el futuro se agrega Room
 * (base de datos local), solo cambia este archivo, no el ViewModel.
 */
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
