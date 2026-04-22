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
import com.example.a563app.model.Jugador
import com.example.a563app.view.adapter.JugadorAdapter
import com.example.a563app.viewmodel.JugadorViewModel
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.snackbar.Snackbar
import com.example.a563app.R

class JugadorFragment : Fragment() {

    private val viewModel: JugadorViewModel by viewModels()
    private lateinit var adapter: JugadorAdapter

    private lateinit var recyclerView: RecyclerView
    private lateinit var fab: FloatingActionButton
    private lateinit var progressBar: ProgressBar
    private lateinit var btnTodos: Button
    private lateinit var btnFiltrarEquipo: Button
    private lateinit var btnFiltrarPosicion: Button

    private var listaEquipos: List<Equipo> = emptyList()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_jugador, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        recyclerView = view.findViewById(R.id.recyclerView)
        fab = view.findViewById(R.id.fab)
        progressBar = view.findViewById(R.id.progressBar)
        btnTodos = view.findViewById(R.id.btnTodos)
        btnFiltrarEquipo = view.findViewById(R.id.btnFiltrarEquipo)
        btnFiltrarPosicion = view.findViewById(R.id.btnFiltrarPosicion)

        view.findViewById<Button>(R.id.btnVolver).setOnClickListener {
            requireActivity().supportFragmentManager.popBackStack()
        }

        setupRecyclerView()
        setupObservers()

        fab.setOnClickListener { mostrarDialog(null) }
        btnTodos.setOnClickListener { viewModel.cargarJugadores() }
        btnFiltrarEquipo.setOnClickListener { pedirFiltroEquipo() }
        btnFiltrarPosicion.setOnClickListener { pedirFiltroPosicion() }

        viewModel.cargarJugadores()
        viewModel.cargarEquipos()
    }

    private fun setupRecyclerView() {
        adapter = JugadorAdapter(
            onEdit = { mostrarDialog(it) },
            onDelete = {
                AlertDialog.Builder(requireContext())
                    .setTitle("Eliminar jugador")
                    .setMessage("¿Eliminar a ${it.nombre}?")
                    .setPositiveButton("Eliminar") { _, _ -> viewModel.eliminarJugador(it.idJugador!!) }
                    .setNegativeButton("Cancelar", null).show()
            }
        )
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter
    }

    private fun setupObservers() {
        viewModel.jugadores.observe(viewLifecycleOwner) { adapter.submitList(it) }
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

    private fun pedirFiltroEquipo() {
        if (listaEquipos.isEmpty()) {
            Snackbar.make(requireView(), "Cargando equipos...", Snackbar.LENGTH_SHORT).show()
            viewModel.cargarEquipos(); return
        }
        val nombres = listaEquipos.map { "${it.nombre} (ID: ${it.idEquipo})" }.toTypedArray()
        AlertDialog.Builder(requireContext())
            .setTitle("Filtrar por equipo")
            .setItems(nombres) { _, i -> viewModel.filtrarPorEquipo(listaEquipos[i].idEquipo!!) }
            .setNegativeButton("Cancelar", null).show()
    }

    private fun pedirFiltroPosicion() {
        val posiciones = arrayOf("DEL", "MED", "DEF", "POR")
        AlertDialog.Builder(requireContext())
            .setTitle("Filtrar por posición")
            .setItems(posiciones) { _, i -> viewModel.filtrarPorPosicion(posiciones[i]) }
            .setNegativeButton("Cancelar", null).show()
    }

    private fun mostrarDialog(jugador: Jugador?) {
        if (listaEquipos.isEmpty()) {
            Snackbar.make(requireView(), "Cargando equipos, intenta de nuevo", Snackbar.LENGTH_SHORT).show()
            viewModel.cargarEquipos(); return
        }

        val view = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_jugador, null)
        val etNombre = view.findViewById<EditText>(R.id.etNombre)
        val etPosicion = view.findViewById<EditText>(R.id.etPosicion)
        val etDorsal = view.findViewById<EditText>(R.id.etDorsal)
        val etFechaNac = view.findViewById<EditText>(R.id.etFechaNac)
        val etNacionalidad = view.findViewById<EditText>(R.id.etNacionalidad)
        val spinnerEquipo = view.findViewById<Spinner>(R.id.spinnerEquipo)

        val nombresEquipos = listaEquipos.map { "${it.nombre} (ID: ${it.idEquipo})" }
        val spinnerAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, nombresEquipos)
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerEquipo.adapter = spinnerAdapter

        jugador?.let {
            etNombre.setText(it.nombre)
            etPosicion.setText(it.posicion)
            etDorsal.setText(it.dorsal?.toString() ?: "")
            etFechaNac.setText(it.fechaNac ?: "")
            etNacionalidad.setText(it.nacionalidad)
            val index = listaEquipos.indexOfFirst { e -> e.idEquipo == it.idEquipo }
            if (index >= 0) spinnerEquipo.setSelection(index)
        }

        AlertDialog.Builder(requireContext())
            .setTitle(if (jugador == null) "Nuevo Jugador" else "Editar Jugador")
            .setView(view)
            .setPositiveButton("Guardar") { _, _ ->
                val equipoSeleccionado = listaEquipos[spinnerEquipo.selectedItemPosition]
                val nuevo = Jugador(
                    idJugador = jugador?.idJugador,
                    nombre = etNombre.text.toString(),
                    posicion = etPosicion.text.toString(),
                    dorsal = etDorsal.text.toString().toIntOrNull(),
                    fechaNac = etFechaNac.text.toString().ifBlank { null },
                    nacionalidad = etNacionalidad.text.toString(),
                    idEquipo = equipoSeleccionado.idEquipo
                )
                if (jugador == null) viewModel.crearJugador(nuevo)
                else viewModel.actualizarJugador(jugador.idJugador!!, nuevo)
            }
            .setNegativeButton("Cancelar", null).show()
    }
}