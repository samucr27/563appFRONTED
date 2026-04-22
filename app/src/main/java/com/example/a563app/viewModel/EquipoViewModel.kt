package com.example.a563app.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a563app.model.Entrenador
import com.example.a563app.model.Equipo
import com.example.a563app.model.Jugador
import com.example.a563app.repository.EntrenadorRepository
import com.example.a563app.repository.EquipoRepository
import com.example.a563app.repository.JugadorRepository
import kotlinx.coroutines.launch

class EquipoViewModel : ViewModel() {

    private val repository = EquipoRepository()
    private val jugadorRepository = JugadorRepository()
    private val entrenadorRepository = EntrenadorRepository()

    private val _equipos = MutableLiveData<List<Equipo>>()
    val equipos: LiveData<List<Equipo>> get() = _equipos

    private val _jugadores = MutableLiveData<List<Jugador>>()
    val jugadores: LiveData<List<Jugador>> get() = _jugadores

    private val _entrenadores = MutableLiveData<List<Entrenador>>()
    val entrenadores: LiveData<List<Entrenador>> get() = _entrenadores

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> get() = _isLoading

    private val _mensaje = MutableLiveData<String?>()
    val mensaje: LiveData<String?> get() = _mensaje

    fun cargarEquipos() {
        viewModelScope.launch {
            _isLoading.value = true
            repository.getAll()
                .onSuccess { _equipos.value = it }
                .onFailure { _mensaje.value = "Error: ${it.message}" }
            _isLoading.value = false
        }
    }

    fun cargarJugadoresYEntrenadores() {
        viewModelScope.launch {
            jugadorRepository.getAll()
                .onSuccess { _jugadores.value = it }
            entrenadorRepository.getAll()
                .onSuccess { _entrenadores.value = it }
        }
    }

    fun crearEquipo(equipo: Equipo) {
        viewModelScope.launch {
            _isLoading.value = true
            repository.create(equipo)
                .onSuccess { _mensaje.value = "Equipo creado"; cargarEquipos() }
                .onFailure { _mensaje.value = "Error: ${it.message}" }
            _isLoading.value = false
        }
    }

    fun actualizarEquipo(id: Int, equipo: Equipo) {
        viewModelScope.launch {
            _isLoading.value = true
            repository.update(id, equipo)
                .onSuccess { _mensaje.value = "Equipo actualizado"; cargarEquipos() }
                .onFailure { _mensaje.value = "Error: ${it.message}" }
            _isLoading.value = false
        }
    }

    fun eliminarEquipo(id: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            repository.delete(id)
                .onSuccess { _mensaje.value = "Equipo eliminado"; cargarEquipos() }
                .onFailure { _mensaje.value = "Error: ${it.message}" }
            _isLoading.value = false
        }
    }

    fun limpiarMensaje() { _mensaje.value = null }
}