package com.example.app563.view.fragment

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
import com.example.app563.model.Entrenador
import com.example.app563.model.Equipo
import com.example.app563.view.adapter.EntrenadorAdapter
import com.example.app563.viewmodel.EntrenadorViewModel
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.snackbar.Snackbar
import com.example.a563app.R

class EntrenadorFragment : Fragment() {

    private val viewModel: EntrenadorViewModel by viewModels()
    private lateinit var adapter: EntrenadorAdapter

    private lateinit var recyclerView: RecyclerView
    private lateinit var fab: FloatingActionButton
    private lateinit var progressBar: ProgressBar

    private var listaEquipos: List<Equipo> = emptyList()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_entrenador, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        recyclerView = view.findViewById(R.id.recyclerView)
        fab = view.findViewById(R.id.fab)
        progressBar = view.findViewById(R.id.progressBar)

        view.findViewById<Button>(R.id.btnVolver).setOnClickListener {
            requireActivity().supportFragmentManager.popBackStack()
        }

        setupRecyclerView()
        setupObservers()
        fab.setOnClickListener { mostrarDialog(null) }
        viewModel.cargarEntrenadores()
        viewModel.cargarEquipos()
    }

    private fun setupRecyclerView() {
        adapter = EntrenadorAdapter(
            onEdit = { mostrarDialog(it) },
            onDelete = {
                AlertDialog.Builder(requireContext())
                    .setTitle("Eliminar entrenador")
                    .setMessage("¿Eliminar a ${it.nombre}?")
                    .setPositiveButton("Eliminar") { _, _ -> viewModel.eliminarEntrenador(it.idEntrenador!!) }
                    .setNegativeButton("Cancelar", null).show()
            }
        )
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter
    }

    private fun setupObservers() {
        viewModel.entrenadores.observe(viewLifecycleOwner) { adapter.submitList(it) }
        viewModel.equipos.observe(viewLifecycleOwner) { listaEquipos = it }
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

    private fun mostrarDialog(entrenador: Entrenador?) {
        if (listaEquipos.isEmpty()) {
            Snackbar.make(requireView(), "Cargando equipos, intenta de nuevo", Snackbar.LENGTH_SHORT).show()
            viewModel.cargarEquipos()
            return
        }

        val view = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_entrenador, null)
        val etNombre = view.findViewById<EditText>(R.id.etNombre)
        val etEspecialidad = view.findViewById<EditText>(R.id.etEspecialidad)
        val spinnerEquipo = view.findViewById<Spinner>(R.id.spinnerEquipo)

        // Armar el spinner con "nombre (id)"
        val nombresEquipos = listaEquipos.map { "${it.nombre} (ID: ${it.idEquipo})" }
        val spinnerAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, nombresEquipos)
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerEquipo.adapter = spinnerAdapter

        entrenador?.let {
            etNombre.setText(it.nombre)
            etEspecialidad.setText(it.especialidad)
            val index = listaEquipos.indexOfFirst { e -> e.idEquipo == it.idEquipo }
            if (index >= 0) spinnerEquipo.setSelection(index)
        }

        AlertDialog.Builder(requireContext())
            .setTitle(if (entrenador == null) "Nuevo Entrenador" else "Editar Entrenador")
            .setView(view)
            .setPositiveButton("Guardar") { _, _ ->
                val equipoSeleccionado = listaEquipos[spinnerEquipo.selectedItemPosition]
                val nuevo = Entrenador(
                    idEntrenador = entrenador?.idEntrenador,
                    nombre = etNombre.text.toString(),
                    especialidad = etEspecialidad.text.toString(),
                    idEquipo = equipoSeleccionado.idEquipo
                )
                if (entrenador == null) viewModel.crearEntrenador(nuevo)
                else viewModel.actualizarEntrenador(entrenador.idEntrenador!!, nuevo)
            }
            .setNegativeButton("Cancelar", null).show()
    }
}