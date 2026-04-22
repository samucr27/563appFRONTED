package com.example.a563app.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a563app.model.Equipo
import com.example.a563app.model.Jugador
import com.example.a563app.repository.EquipoRepository
import com.example.a563app.repository.JugadorRepository
import kotlinx.coroutines.launch

class JugadorViewModel : ViewModel() {

    private val repository = JugadorRepository()
    private val equipoRepository = EquipoRepository()

    private val _jugadores = MutableLiveData<List<Jugador>>()
    val jugadores: LiveData<List<Jugador>> get() = _jugadores

    private val _equipos = MutableLiveData<List<Equipo>>()
    val equipos: LiveData<List<Equipo>> get() = _equipos

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> get() = _isLoading

    private val _mensaje = MutableLiveData<String?>()
    val mensaje: LiveData<String?> get() = _mensaje

    fun cargarJugadores() {
        viewModelScope.launch {
            _isLoading.value = true
            repository.getAll()
                .onSuccess { _jugadores.value = it }
                .onFailure { _mensaje.value = "Error: ${it.message}" }
            _isLoading.value = false
        }
    }

    fun cargarEquipos() {
        viewModelScope.launch {
            equipoRepository.getAll()
                .onSuccess { _equipos.value = it }
                .onFailure { _mensaje.value = "Error cargando equipos: ${it.message}" }
        }
    }

    fun crearJugador(jugador: Jugador) {
        viewModelScope.launch {
            _isLoading.value = true
            repository.create(jugador)
                .onSuccess { _mensaje.value = "Jugador creado"; cargarJugadores() }
                .onFailure { _mensaje.value = "Error: ${it.message}" }
            _isLoading.value = false
        }
    }

    fun actualizarJugador(id: Int, jugador: Jugador) {
        viewModelScope.launch {
            _isLoading.value = true
            repository.update(id, jugador)
                .onSuccess { _mensaje.value = "Jugador actualizado"; cargarJugadores() }
                .onFailure { _mensaje.value = "Error: ${it.message}" }
            _isLoading.value = false
        }
    }

    fun eliminarJugador(id: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            repository.delete(id)
                .onSuccess { _mensaje.value = "Jugador eliminado"; cargarJugadores() }
                .onFailure { _mensaje.value = "Error: ${it.message}" }
            _isLoading.value = false
        }
    }

    fun filtrarPorEquipo(idEquipo: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            repository.getAll()
                .onSuccess { _jugadores.value = it.filter { j -> j.idEquipo == idEquipo } }
                .onFailure { _mensaje.value = "Error: ${it.message}" }
            _isLoading.value = false
        }
    }

    fun filtrarPorPosicion(posicion: String) {
        viewModelScope.launch {
            _isLoading.value = true
            repository.getAll()
                .onSuccess { _jugadores.value = it.filter { j -> j.posicion.contains(posicion, ignoreCase = true) } }
                .onFailure { _mensaje.value = "Error: ${it.message}" }
            _isLoading.value = false
        }
    }

    fun limpiarMensaje() { _mensaje.value = null }
}