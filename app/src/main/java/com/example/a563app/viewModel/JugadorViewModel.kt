package com.example.app563.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.app563.model.Jugador
import com.example.app563.repository.JugadorRepository
import kotlinx.coroutines.launch

class JugadorViewModel : ViewModel() {

    private val repository = JugadorRepository()

    private val _jugadores = MutableLiveData<List<Jugador>>()
    val jugadores: LiveData<List<Jugador>> get() = _jugadores

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> get() = _isLoading

    private val _mensaje = MutableLiveData<String?>()
    val mensaje: LiveData<String?> get() = _mensaje

    fun cargarJugadores() {
        viewModelScope.launch {
            _isLoading.value = true
            val result = repository.getAll()
            result.onSuccess { _jugadores.value = it }
            result.onFailure { _mensaje.value = "Error: ${it.message}" }
            _isLoading.value = false
        }
    }

    fun crearJugador(jugador: Jugador) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = repository.create(jugador)
            result.onSuccess {
                _mensaje.value = "Jugador creado"
                cargarJugadores()
            }
            result.onFailure { _mensaje.value = "Error: ${it.message}" }
            _isLoading.value = false
        }
    }

    fun actualizarJugador(id: Int, jugador: Jugador) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = repository.update(id, jugador)
            result.onSuccess {
                _mensaje.value = "Jugador actualizado"
                cargarJugadores()
            }
            result.onFailure { _mensaje.value = "Error: ${it.message}" }
            _isLoading.value = false
        }
    }

    fun eliminarJugador(id: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = repository.delete(id)
            result.onSuccess {
                _mensaje.value = "Jugador eliminado"
                cargarJugadores()
            }
            result.onFailure { _mensaje.value = "Error: ${it.message}" }
            _isLoading.value = false
        }
    }

    // --- Filtros ---
    fun filtrarPorEquipo(idEquipo: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            // Traemos todos y filtramos en memoria
            val result = repository.getAll()
            result.onSuccess { lista ->
                _jugadores.value = lista.filter { it.idEquipo == idEquipo }
            }
            result.onFailure { _mensaje.value = "Error: ${it.message}" }
            _isLoading.value = false
        }
    }

    fun filtrarPorPosicion(posicion: String) {
        viewModelScope.launch {
            _isLoading.value = true
            // Traemos todos y filtramos en memoria
            val result = repository.getAll()
            result.onSuccess { lista ->
                _jugadores.value = lista.filter {
                    it.posicion.contains(posicion, ignoreCase = true)
                }
            }
            result.onFailure { _mensaje.value = "Error: ${it.message}" }
            _isLoading.value = false
        }
    }

    fun limpiarMensaje() { _mensaje.value = null }
}