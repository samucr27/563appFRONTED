package com.example.app563.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.app563.model.Equipo
import com.example.app563.repository.EquipoRepository
import kotlinx.coroutines.launch

class EquipoViewModel : ViewModel() {

    // Asegúrate de tener creado EquipoRepository, igual que como hiciste con EntrenadorRepository
    private val repository = EquipoRepository()

    private val _equipos = MutableLiveData<List<Equipo>>()
    val equipos: LiveData<List<Equipo>> get() = _equipos

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> get() = _isLoading

    private val _mensaje = MutableLiveData<String?>()
    val mensaje: LiveData<String?> get() = _mensaje

    fun cargarEquipos() {
        viewModelScope.launch {
            _isLoading.value = true
            val result = repository.getAll()
            result.onSuccess { _equipos.value = it }
            result.onFailure { _mensaje.value = "Error: ${it.message}" }
            _isLoading.value = false
        }
    }

    fun crearEquipo(equipo: Equipo) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = repository.create(equipo)
            result.onSuccess {
                _mensaje.value = "Equipo creado"
                cargarEquipos()
            }
            result.onFailure { _mensaje.value = "Error: ${it.message}" }
            _isLoading.value = false
        }
    }

    fun actualizarEquipo(id: Int, equipo: Equipo) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = repository.update(id, equipo)
            result.onSuccess {
                _mensaje.value = "Equipo actualizado"
                cargarEquipos()
            }
            result.onFailure { _mensaje.value = "Error: ${it.message}" }
            _isLoading.value = false
        }
    }

    fun eliminarEquipo(id: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = repository.delete(id)
            result.onSuccess {
                _mensaje.value = "Equipo eliminado"
                cargarEquipos()
            }
            result.onFailure { _mensaje.value = "Error: ${it.message}" }
            _isLoading.value = false
        }
    }

    fun limpiarMensaje() { _mensaje.value = null }
}