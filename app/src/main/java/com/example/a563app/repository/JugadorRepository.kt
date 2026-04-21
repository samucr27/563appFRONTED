package com.example.app563.repository

import com.example.app563.model.Jugador
import com.example.app563.service.RetrofitClient

/**
 * REPOSITORY - JugadorRepository
 * Carpeta: app/src/main/java/com/example/app563/repository/
 *
 * Responsabilidad: Fuente de verdad para los datos de Jugador.
 * Expone métodos suspendidos que el ViewModel llama desde una corrutina.
 * Incluye las consultas especiales del backend: getByEquipo y getConMasDeXGoles.
 */
class JugadorRepository {

    private val service = RetrofitClient.jugadorService

    suspend fun getAll(): Result<List<Jugador>> = runCatching {
        service.getAll().body() ?: error("Respuesta vacía")
    }

    suspend fun getById(id: Int): Result<Jugador> = runCatching {
        service.getById(id).body() ?: error("Jugador no encontrado")
    }

    suspend fun create(jugador: Jugador): Result<Jugador> = runCatching {
        service.create(jugador).body() ?: error("Error al crear jugador")
    }

    suspend fun update(id: Int, jugador: Jugador): Result<Jugador> = runCatching {
        service.update(id, jugador).body() ?: error("Error al actualizar jugador")
    }

    suspend fun delete(id: Int): Result<Unit> = runCatching {
        service.delete(id)
        Unit
    }

    suspend fun getByEquipo(idEquipo: Int): Result<List<Jugador>> = runCatching {
        service.getByEquipo(idEquipo).body() ?: error("Sin jugadores para ese equipo")
    }

    suspend fun getConMasDeXGoles(cantidad: Int): Result<List<Jugador>> = runCatching {
        service.getConMasDeXGoles(cantidad).body() ?: error("Sin resultados")
    }
}
