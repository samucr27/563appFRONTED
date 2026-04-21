package com.example.app563.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.app563.model.Equipo
import com.example.app563.view.adapter.EquipoAdapter
import com.example.app563.viewmodel.EquipoViewModel
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.snackbar.Snackbar
import com.example.a563app.R

class EquipoFragment : Fragment() {

    private val viewModel: EquipoViewModel by viewModels()
    private lateinit var adapter: EquipoAdapter

    private lateinit var recyclerView: RecyclerView
    private lateinit var fab: FloatingActionButton
    private lateinit var progressBar: ProgressBar
    private lateinit var tvContador: TextView

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_equipo, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        recyclerView = view.findViewById(R.id.recyclerView)
        fab = view.findViewById(R.id.fab)
        progressBar = view.findViewById(R.id.progressBar)
        tvContador = view.findViewById(R.id.tvContador)

        view.findViewById<Button>(R.id.btnVolver).setOnClickListener {
            requireActivity().supportFragmentManager.popBackStack()
        }

        setupRecyclerView()
        setupObservers()
        fab.setOnClickListener { mostrarDialog(null) }
        viewModel.cargarEquipos()
    }

    private fun setupRecyclerView() {
        adapter = EquipoAdapter(
            onEdit = { mostrarDialog(it) },
            onDelete = {
                AlertDialog.Builder(requireContext())
                    .setTitle("Eliminar equipo")
                    .setMessage("¿Eliminar ${it.nombre}?")
                    .setPositiveButton("Eliminar") { _, _ -> viewModel.eliminarEquipo(it.idEquipo!!) }
                    .setNegativeButton("Cancelar", null)
                    .show()
            }
        )
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter
    }

    private fun setupObservers() {
        viewModel.equipos.observe(viewLifecycleOwner) { lista ->
            adapter.submitList(lista)
            tvContador.text = "${lista.size} equipos"
        }
        viewModel.isLoading.observe(viewLifecycleOwner) {
            progressBar.visibility = if (it) View.VISIBLE else View.GONE
        }
        viewModel.mensaje.observe(viewLifecycleOwner) { msg ->
            msg?.let {
                Snackbar.make(requireView(), it, Snackbar.LENGTH_SHORT)
                    .setBackgroundTint(0xFF1A1A2E.toInt())
                    .setTextColor(0xFF00E676.toInt())
                    .show()
                viewModel.limpiarMensaje()
            }
        }
    }

    private fun mostrarDialog(equipo: Equipo?) {
        val view = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_equipo, null)

        val etNombre = view.findViewById<EditText>(R.id.etNombre)
        val etCiudad = view.findViewById<EditText>(R.id.etCiudad)
        val etFundacion = view.findViewById<EditText>(R.id.etFundacion)

        equipo?.let {
            etNombre.setText(it.nombre)
            etCiudad.setText(it.ciudad)
            etFundacion.setText(it.fundacion ?: "")
        }

        AlertDialog.Builder(requireContext())
            .setTitle(if (equipo == null) "Nuevo Equipo" else "Editar Equipo")
            .setView(view)
            .setPositiveButton("Guardar") { _, _ ->
                val nombreStr = etNombre.text.toString().trim()
                val ciudadStr = etCiudad.text.toString().trim()
                var fundacionStr = etFundacion.text.toString().trim().ifBlank { null }

                if (fundacionStr != null && fundacionStr.matches(Regex("\\d{4}"))) {
                    fundacionStr = "$fundacionStr-01-01"
                }

                if (nombreStr.isEmpty() || ciudadStr.isEmpty()) {
                    Snackbar.make(requireView(), "Nombre y ciudad son obligatorios", Snackbar.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val nuevo = Equipo(
                    idEquipo = equipo?.idEquipo,
                    nombre = nombreStr,
                    ciudad = ciudadStr,
                    fundacion = fundacionStr
                )
                if (equipo == null) viewModel.crearEquipo(nuevo)
                else viewModel.actualizarEquipo(equipo.idEquipo!!, nuevo)
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
}