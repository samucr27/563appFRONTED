package com.example.app563.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.app563.model.Partido
import com.example.app563.repository.PartidoRepository
import kotlinx.coroutines.launch

class PartidoViewModel : ViewModel() {

    private val repository = PartidoRepository()

    private val _partidos = MutableLiveData<List<Partido>>()
    val partidos: LiveData<List<Partido>> get() = _partidos

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> get() = _isLoading

    private val _mensaje = MutableLiveData<String?>()
    val mensaje: LiveData<String?> get() = _mensaje

    // Variables para las consultas especiales
    private val _totalGoles = MutableLiveData<Int>()
    val totalGoles: LiveData<Int> get() = _totalGoles

    private val _resultados = MutableLiveData<List<Map<String, Any>>>()
    val resultados: LiveData<List<Map<String, Any>>> get() = _resultados

    fun cargarPartidos() {
        viewModelScope.launch {
            _isLoading.value = true
            val result = repository.getAll()
            result.onSuccess { _partidos.value = it }
            result.onFailure { _mensaje.value = "Error: ${it.message}" }
            _isLoading.value = false
        }
    }

    fun crearPartido(partido: Partido) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = repository.create(partido)
            result.onSuccess {
                _mensaje.value = "Partido creado"
                cargarPartidos()
            }
            result.onFailure { _mensaje.value = "Error: ${it.message}" }
            _isLoading.value = false
        }
    }

    fun actualizarPartido(id: Int, partido: Partido) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = repository.update(id, partido)
            result.onSuccess {
                _mensaje.value = "Partido actualizado"
                cargarPartidos()
            }
            result.onFailure { _mensaje.value = "Error: ${it.message}" }
            _isLoading.value = false
        }
    }

    fun eliminarPartido(id: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = repository.delete(id)
            result.onSuccess {
                _mensaje.value = "Partido eliminado"
                cargarPartidos()
            }
            result.onFailure { _mensaje.value = "Error: ${it.message}" }
            _isLoading.value = false
        }
    }

    // --- MAGIA: Cálculos en memoria sin tocar el Repository ---

    fun consultarTotalGoles(idEquipo: Int) {
        val listaPartidos = _partidos.value ?: emptyList()
        var sumaGoles = 0

        listaPartidos.forEach { partido ->
            if (partido.idEquipoLocal == idEquipo) {
                sumaGoles += (partido.golesLocal ?: 0)
            }
            if (partido.idEquipoVisita == idEquipo) {
                sumaGoles += (partido.golesVisita ?: 0)
            }
        }

        _totalGoles.value = sumaGoles
    }

    fun cargarResultados() {
        val listaPartidos = _partidos.value ?: emptyList()

        // Transformamos la lista de partidos en la lista de mapas que espera tu código
        val listaResultados = listaPartidos.map { partido ->
            mapOf(
                "Fecha" to (partido.fecha ?: "S/F"),
                "Local" to "Eq ${partido.idEquipoLocal ?: "-"}",
                "Goles" to "${partido.golesLocal ?: 0} - ${partido.golesVisita ?: 0}",
                "Visita" to "Eq ${partido.idEquipoVisita ?: "-"}"
            )
        }

        _resultados.value = listaResultados
    }

    fun limpiarMensaje() { _mensaje.value = null }
}