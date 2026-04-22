package com.example.a563app.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a563app.model.Entrenador
import com.example.a563app.model.Equipo
import com.example.a563app.repository.EntrenadorRepository
import com.example.a563app.repository.EquipoRepository
import kotlinx.coroutines.launch

class EntrenadorViewModel : ViewModel() {

    private val repository = EntrenadorRepository()
    private val equipoRepository = EquipoRepository()

    private val _entrenadores = MutableLiveData<List<Entrenador>>()
    val entrenadores: LiveData<List<Entrenador>> = _entrenadores

    private val _entrenador = MutableLiveData<Entrenador?>()
    val entrenador: LiveData<Entrenador?> = _entrenador

    private val _equipos = MutableLiveData<List<Equipo>>()
    val equipos: LiveData<List<Equipo>> = _equipos

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _mensaje = MutableLiveData<String?>()
    val mensaje: LiveData<String?> = _mensaje

    fun cargarEntrenadores() {
        viewModelScope.launch {
            _isLoading.value = true
            repository.getAll()
                .onSuccess { _entrenadores.value = it }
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

    fun cargarEntrenadorPorId(id: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            repository.getById(id)
                .onSuccess { _entrenador.value = it }
                .onFailure { _mensaje.value = "Error: ${it.message}" }
            _isLoading.value = false
        }
    }

    fun crearEntrenador(entrenador: Entrenador) {
        viewModelScope.launch {
            _isLoading.value = true
            repository.create(entrenador)
                .onSuccess { _mensaje.value = "Entrenador creado exitosamente"; cargarEntrenadores() }
                .onFailure { _mensaje.value = "Error al crear: ${it.message}" }
            _isLoading.value = false
        }
    }

    fun actualizarEntrenador(id: Int, entrenador: Entrenador) {
        viewModelScope.launch {
            _isLoading.value = true
            repository.update(id, entrenador)
                .onSuccess { _mensaje.value = "Entrenador actualizado"; cargarEntrenadores() }
                .onFailure { _mensaje.value = "Error al actualizar: ${it.message}" }
            _isLoading.value = false
        }
    }

    fun eliminarEntrenador(id: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            repository.delete(id)
                .onSuccess { _mensaje.value = "Entrenador eliminado"; cargarEntrenadores() }
                .onFailure { _mensaje.value = "Error al eliminar: ${it.message}" }
            _isLoading.value = false
        }
    }

    fun limpiarMensaje() { _mensaje.value = null }
}