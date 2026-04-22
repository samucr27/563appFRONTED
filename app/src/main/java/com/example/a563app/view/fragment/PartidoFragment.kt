package com.example.a563app.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Spinner
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.a563app.model.Equipo
import com.example.a563app.model.Partido
import com.example.a563app.view.adapter.PartidoAdapter
import com.example.a563app.viewmodel.PartidoViewModel
import com.example.a563app.repository.EquipoRepository
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.snackbar.Snackbar
import com.example.a563app.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class PartidoFragment : Fragment() {

    private val viewModel: PartidoViewModel by viewModels()
    private lateinit var adapter: PartidoAdapter

    private lateinit var recyclerView: RecyclerView
    private lateinit var fab: FloatingActionButton
    private lateinit var progressBar: ProgressBar
    private lateinit var btnResultados: Button
    private lateinit var btnTotalGoles: Button

    private var listaEquipos: List<Equipo> = emptyList()
    private val equipoRepository = EquipoRepository()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_partido, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        recyclerView = view.findViewById(R.id.recyclerView)
        fab = view.findViewById(R.id.fab)
        progressBar = view.findViewById(R.id.progressBar)
        btnResultados = view.findViewById(R.id.btnResultados)
        btnTotalGoles = view.findViewById(R.id.btnTotalGoles)

        view.findViewById<Button>(R.id.btnVolver).setOnClickListener {
            requireActivity().supportFragmentManager.popBackStack()
        }

        cargarEquiposYPartidos()
        setupObservers()

        fab.setOnClickListener { mostrarDialog(null) }
        btnResultados.setOnClickListener { viewModel.cargarResultados() }
        btnTotalGoles.setOnClickListener { pedirEquipoGoles() }
    }

    private fun cargarEquiposYPartidos() {
        progressBar.visibility = View.VISIBLE
        CoroutineScope(Dispatchers.Main).launch {
            equipoRepository.getAll().onSuccess {
                listaEquipos = it
                setupRecyclerView()
                viewModel.cargarPartidos()
            }.onFailure {
                progressBar.visibility = View.GONE
                Snackbar.make(requireView(), "Error al cargar equipos", Snackbar.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupRecyclerView() {
        adapter = PartidoAdapter(
            listaEquipos = listaEquipos,
            onEdit = { mostrarDialog(it) },
            onDelete = {
                AlertDialog.Builder(requireContext())
                    .setTitle("Eliminar partido")
                    .setMessage("¿Eliminar partido del ${it.fecha}?")
                    .setPositiveButton("Eliminar") { _, _ -> viewModel.eliminarPartido(it.idPartido!!) }
                    .setNegativeButton("Cancelar", null).show()
            }
        )
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter
    }

    private fun setupObservers() {
        viewModel.partidos.observe(viewLifecycleOwner) { adapter.submitList(it) }
        viewModel.totalGoles.observe(viewLifecycleOwner) { total ->
            Snackbar.make(requireView(), "Total goles del equipo: $total", Snackbar.LENGTH_LONG)
                .setBackgroundTint(0xFF1A1A2E.toInt()).setTextColor(0xFF00E676.toInt()).show()
        }
        viewModel.resultados.observe(viewLifecycleOwner) { resultados ->
            val texto = if (resultados.isEmpty()) "Sin resultados"
            else resultados.joinToString("\n\n") { mapa ->
                mapa.entries.joinToString("  |  ") { "${it.key}: ${it.value}" }
            }
            AlertDialog.Builder(requireContext())
                .setTitle("Resultados de partidos")
                .setMessage(texto)
                .setPositiveButton("Cerrar", null).show()
        }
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

    private fun pedirEquipoGoles() {
        if (listaEquipos.isEmpty()) {
            Snackbar.make(requireView(), "Cargando equipos...", Snackbar.LENGTH_SHORT).show()
            cargarEquiposYPartidos(); return
        }
        val nombres = listaEquipos.map { "${it.nombre} (ID: ${it.idEquipo})" }.toTypedArray()
        AlertDialog.Builder(requireContext())
            .setTitle("Total goles por equipo")
            .setItems(nombres) { _, i -> viewModel.consultarTotalGoles(listaEquipos[i].idEquipo!!) }
            .setNegativeButton("Cancelar", null).show()
    }

    private fun mostrarDialog(partido: Partido?) {
        if (listaEquipos.isEmpty()) {
            Snackbar.make(requireView(), "Cargando equipos, intenta de nuevo", Snackbar.LENGTH_SHORT).show()
            cargarEquiposYPartidos(); return
        }

        val view = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_partido, null)
        val etFecha = view.findViewById<EditText>(R.id.etFecha)
        val etEstadio = view.findViewById<EditText>(R.id.etEstadio)
        val spinnerLocal = view.findViewById<Spinner>(R.id.spinnerEquipoLocal)
        val spinnerVisita = view.findViewById<Spinner>(R.id.spinnerEquipoVisita)
        val etGolesLocal = view.findViewById<EditText>(R.id.etGolesLocal)
        val etGolesVisita = view.findViewById<EditText>(R.id.etGolesVisita)

        val nombres = listaEquipos.map { "${it.nombre} (ID: ${it.idEquipo})" }
        val spinnerAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, nombres)
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerLocal.adapter = spinnerAdapter
        spinnerVisita.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, nombres).also {
            it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }

        partido?.let {
            etFecha.setText(it.fecha ?: "")
            etEstadio.setText(it.estadio)
            etGolesLocal.setText(it.golesLocal?.toString() ?: "")
            etGolesVisita.setText(it.golesVisita?.toString() ?: "")
            val iLocal = listaEquipos.indexOfFirst { e -> e.idEquipo == it.idEquipoLocal }
            val iVisita = listaEquipos.indexOfFirst { e -> e.idEquipo == it.idEquipoVisita }
            if (iLocal >= 0) spinnerLocal.setSelection(iLocal)
            if (iVisita >= 0) spinnerVisita.setSelection(iVisita)
        }

        AlertDialog.Builder(requireContext())
            .setTitle(if (partido == null) "Nuevo Partido" else "Editar Partido")
            .setView(view)
            .setPositiveButton("Guardar") { _, _ ->
                val nuevo = Partido(
                    idPartido = partido?.idPartido,
                    fecha = etFecha.text.toString().ifBlank { null },
                    estadio = etEstadio.text.toString(),
                    idEquipoLocal = listaEquipos[spinnerLocal.selectedItemPosition].idEquipo,
                    idEquipoVisita = listaEquipos[spinnerVisita.selectedItemPosition].idEquipo,
                    golesLocal = etGolesLocal.text.toString().toIntOrNull(),
                    golesVisita = etGolesVisita.text.toString().toIntOrNull()
                )
                if (partido == null) viewModel.crearPartido(nuevo)
                else viewModel.actualizarPartido(partido.idPartido!!, nuevo)
            }
            .setNegativeButton("Cancelar", null).show()
    }
}