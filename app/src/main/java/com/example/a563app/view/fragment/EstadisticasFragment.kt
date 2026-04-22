package com.example.a563app.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.a563app.model.EstadisticasJugador
import com.example.a563app.model.Jugador
import com.example.a563app.repository.JugadorRepository
import com.example.a563app.view.adapter.EstadisticasJugadorAdapter
import com.example.a563app.viewmodel.EstadisticasJugadorViewModel
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.snackbar.Snackbar
import com.example.a563app.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class EstadisticasFragment : Fragment() {

    private val viewModel: EstadisticasJugadorViewModel by viewModels()
    private lateinit var adapter: EstadisticasJugadorAdapter

    private lateinit var recyclerView: RecyclerView
    private lateinit var fab: FloatingActionButton
    private lateinit var progressBar: ProgressBar

    private var listaJugadores: List<Jugador> = emptyList()
    private val jugadorRepository = JugadorRepository()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_estadisticas, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        recyclerView = view.findViewById(R.id.recyclerView)
        fab = view.findViewById(R.id.fab)
        progressBar = view.findViewById(R.id.progressBar)

        view.findViewById<Button>(R.id.btnVolver).setOnClickListener {
            requireActivity().supportFragmentManager.popBackStack()
        }

        setupObservers()
        fab.setOnClickListener { mostrarDialog(null) }

        cargarJugadoresYEstadisticas()
    }

    private fun cargarJugadoresYEstadisticas() {
        progressBar.visibility = View.VISIBLE
        CoroutineScope(Dispatchers.Main).launch {
            jugadorRepository.getAll().onSuccess { jugadores ->
                listaJugadores = jugadores
                setupRecyclerView()
                viewModel.cargarEstadisticas()
            }.onFailure {
                progressBar.visibility = View.GONE
                Snackbar.make(requireView(), "Error al cargar jugadores", Snackbar.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupRecyclerView() {
        adapter = EstadisticasJugadorAdapter(
            listaJugadores = listaJugadores,
            onEdit = { mostrarDialog(it) },
            onDelete = {
                AlertDialog.Builder(requireContext())
                    .setTitle("Eliminar estadística")
                    .setMessage("¿Eliminar estadística #${it.idEstadistica}?")
                    .setPositiveButton("Eliminar") { _, _ -> viewModel.eliminarEstadistica(it.idEstadistica!!) }
                    .setNegativeButton("Cancelar", null).show()
            }
        )
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter
    }

    private fun setupObservers() {
        viewModel.estadisticas.observe(viewLifecycleOwner) { adapter.submitList(it) }
        viewModel.isLoading.observe(viewLifecycleOwner) {
            progressBar.visibility = if (it) View.VISIBLE else View.GONE
        }
        viewModel.mensaje.observe(viewLifecycleOwner) { msg ->
            msg?.let {
                Snackbar.make(requireView(), it, Snackbar.LENGTH_SHORT)
                    .setBackgroundTint(0xFF1A1A2E.toInt()).setTextColor(0xFF00E676.toInt()).show()
                viewModel.limpiarMensaje()
            }
        }
    }

    private fun mostrarDialog(e: EstadisticasJugador?) {
        val view = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_estadisticas, null)

        val etIdJugador = view.findViewById<EditText>(R.id.etIdJugador)
        val etIdPartido = view.findViewById<EditText>(R.id.etIdPartido)
        val etMinutos = view.findViewById<EditText>(R.id.etMinutos)
        val etGoles = view.findViewById<EditText>(R.id.etGoles)
        val etAsistencias = view.findViewById<EditText>(R.id.etAsistencias)
        val etTarjetasAmarillas = view.findViewById<EditText>(R.id.etTarjetasAmarillas)
        val etTarjetasRojas = view.findViewById<EditText>(R.id.etTarjetasRojas)

        e?.let {
            etIdJugador.setText(it.idJugador?.toString() ?: "")
            etIdPartido.setText(it.idPartido?.toString() ?: "")
            etMinutos.setText(it.minutosJugados?.toString() ?: "")
            etGoles.setText(it.goles?.toString() ?: "")
            etAsistencias.setText(it.asistencias?.toString() ?: "")
            etTarjetasAmarillas.setText(it.tarjetasAmarillas?.toString() ?: "")
            etTarjetasRojas.setText(it.tarjetasRojas?.toString() ?: "")
        }

        AlertDialog.Builder(requireContext())
            .setTitle(if (e == null) "Nueva Estadística" else "Editar Estadística")
            .setView(view)
            .setPositiveButton("Guardar") { _, _ ->
                val nueva = EstadisticasJugador(
                    idEstadistica = e?.idEstadistica,
                    idJugador = etIdJugador.text.toString().toIntOrNull(),
                    idPartido = etIdPartido.text.toString().toIntOrNull(),
                    minutosJugados = etMinutos.text.toString().toIntOrNull(),
                    goles = etGoles.text.toString().toIntOrNull(),
                    asistencias = etAsistencias.text.toString().toIntOrNull(),
                    tarjetasAmarillas = etTarjetasAmarillas.text.toString().toIntOrNull(),
                    tarjetasRojas = etTarjetasRojas.text.toString().toIntOrNull()
                )
                if (e == null) viewModel.crearEstadistica(nueva)
                else viewModel.actualizarEstadistica(e.idEstadistica!!, nueva)
            }
            .setNegativeButton("Cancelar", null).show()
    }
}