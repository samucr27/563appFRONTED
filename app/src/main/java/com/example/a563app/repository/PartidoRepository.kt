package com.example.app563.repository

import com.example.app563.model.Partido
import com.example.app563.service.RetrofitClient

/**
 * REPOSITORY - PartidoRepository
 * Carpeta: app/src/main/java/com/example/app563/repository/
 *
 * Responsabilidad: Fuente de verdad para los datos de Partido.
 * Incluye las consultas nativas del backend:
 *   - getTotalGoles(idEquipo): total de goles de un equipo
 *   - getResultados(): lista de resultados con nombres de equipos
 */
class PartidoRepository {

    private val service = RetrofitClient.partidoService

    suspend fun getAll(): Result<List<Partido>> = runCatching {
        service.getAll().body() ?: error("Respuesta vacía")
    }

    suspend fun getById(id: Int): Result<Partido> = runCatching {
        service.getById(id).body() ?: error("Partido no encontrado")
    }

    suspend fun create(partido: Partido): Result<Partido> = runCatching {
        service.create(partido).body() ?: error("Error al crear partido")
    }

    suspend fun update(id: Int, partido: Partido): Result<Partido> = runCatching {
        service.update(id, partido).body() ?: error("Error al actualizar partido")
    }

    suspend fun delete(id: Int): Result<Unit> = runCatching {
        service.delete(id)
        Unit
    }

    suspend fun getTotalGoles(idEquipo: Int): Result<Int> = runCatching {
        service.getTotalGoles(idEquipo).body() ?: 0
    }

    suspend fun getResultados(): Result<List<Map<String, Any>>> = runCatching {
        service.getResultados().body() ?: emptyList()
    }
}
