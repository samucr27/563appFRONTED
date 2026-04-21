package com.example.app563.view.fragment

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
import com.example.app563.model.Partido
import com.example.app563.view.adapter.PartidoAdapter
import com.example.app563.viewmodel.PartidoViewModel
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.snackbar.Snackbar
import com.example.a563app.R

class PartidoFragment : Fragment() {

    private val viewModel: PartidoViewModel by viewModels()
    private lateinit var adapter: PartidoAdapter

    private lateinit var recyclerView: RecyclerView
    private lateinit var fab: FloatingActionButton
    private lateinit var progressBar: ProgressBar
    private lateinit var btnResultados: Button
    private lateinit var btnTotalGoles: Button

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

        setupRecyclerView()
        setupObservers()

        fab.setOnClickListener { mostrarDialog(null) }
        btnResultados.setOnClickListener { viewModel.cargarResultados() }
        btnTotalGoles.setOnClickListener { pedirEquipoGoles() }

        viewModel.cargarPartidos()
    }

    private fun setupRecyclerView() {
        adapter = PartidoAdapter(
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
        val input = EditText(requireContext()).apply { hint = "ID del equipo" }
        AlertDialog.Builder(requireContext())
            .setTitle("Total goles por equipo")
            .setView(input)
            .setPositiveButton("Consultar") { _, _ ->
                input.text.toString().toIntOrNull()?.let { viewModel.consultarTotalGoles(it) }
            }
            .setNegativeButton("Cancelar", null).show()
    }

    private fun mostrarDialog(partido: Partido?) {
        val view = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_partido, null)

        val etFecha = view.findViewById<EditText>(R.id.etFecha)
        val etEstadio = view.findViewById<EditText>(R.id.etEstadio)
        val etIdEquipoLocal = view.findViewById<EditText>(R.id.etIdEquipoLocal)
        val etIdEquipoVisita = view.findViewById<EditText>(R.id.etIdEquipoVisita)
        val etGolesLocal = view.findViewById<EditText>(R.id.etGolesLocal)
        val etGolesVisita = view.findViewById<EditText>(R.id.etGolesVisita)

        partido?.let {
            etFecha.setText(it.fecha ?: "")
            etEstadio.setText(it.estadio)
            etIdEquipoLocal.setText(it.idEquipoLocal?.toString() ?: "")
            etIdEquipoVisita.setText(it.idEquipoVisita?.toString() ?: "")
            etGolesLocal.setText(it.golesLocal?.toString() ?: "")
            etGolesVisita.setText(it.golesVisita?.toString() ?: "")
        }

        AlertDialog.Builder(requireContext())
            .setTitle(if (partido == null) "Nuevo Partido" else "Editar Partido")
            .setView(view)
            .setPositiveButton("Guardar") { _, _ ->
                val nuevo = Partido(
                    idPartido = partido?.idPartido,
                    fecha = etFecha.text.toString().ifBlank { null },
                    estadio = etEstadio.text.toString(),
                    idEquipoLocal = etIdEquipoLocal.text.toString().toIntOrNull(),
                    idEquipoVisita = etIdEquipoVisita.text.toString().toIntOrNull(),
                    golesLocal = etGolesLocal.text.toString().toIntOrNull(),
                    golesVisita = etGolesVisita.text.toString().toIntOrNull()
                )
                if (partido == null) viewModel.crearPartido(nuevo)
                else viewModel.actualizarPartido(partido.idPartido!!, nuevo)
            }
            .setNegativeButton("Cancelar", null).show()
    }
}