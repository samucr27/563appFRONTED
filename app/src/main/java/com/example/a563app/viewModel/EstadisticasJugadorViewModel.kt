package com.example.app563.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.app563.model.EstadisticasJugador
import com.example.app563.repository.EstadisticasJugadorRepository // Asumo que lo llamaste así
import kotlinx.coroutines.launch

class EstadisticasJugadorViewModel : ViewModel() {

    private val repository = EstadisticasJugadorRepository()

    private val _estadisticas = MutableLiveData<List<EstadisticasJugador>>()
    val estadisticas: LiveData<List<EstadisticasJugador>> get() = _estadisticas

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> get() = _isLoading

    private val _mensaje = MutableLiveData<String?>()
    val mensaje: LiveData<String?> get() = _mensaje

    fun cargarEstadisticas() {
        viewModelScope.launch {
            _isLoading.value = true
            val result = repository.getAll()
            result.onSuccess { _estadisticas.value = it }
            result.onFailure { _mensaje.value = "Error: ${it.message}" }
            _isLoading.value = false
        }
    }

    fun crearEstadistica(estadistica: EstadisticasJugador) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = repository.create(estadistica)
            result.onSuccess {
                _mensaje.value = "Estadística creada"
                cargarEstadisticas()
            }
            result.onFailure { _mensaje.value = "Error: ${it.message}" }
            _isLoading.value = false
        }
    }

    fun actualizarEstadistica(id: Int, estadistica: EstadisticasJugador) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = repository.update(id, estadistica)
            result.onSuccess {
                _mensaje.value = "Estadística actualizada"
                cargarEstadisticas()
            }
            result.onFailure { _mensaje.value = "Error: ${it.message}" }
            _isLoading.value = false
        }
    }

    fun eliminarEstadistica(id: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = repository.delete(id)
            result.onSuccess {
                _mensaje.value = "Estadística eliminada"
                cargarEstadisticas()
            }
            result.onFailure { _mensaje.value = "Error: ${it.message}" }
            _isLoading.value = false
        }
    }

    fun limpiarMensaje() { _mensaje.value = null }
}