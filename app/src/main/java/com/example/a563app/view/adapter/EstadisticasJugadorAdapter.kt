package com.example.app563.view.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.app563.model.EstadisticasJugador

// El import clave para encontrar los recursos
import com.example.a563app.R

class EstadisticasJugadorAdapter(
    private val onEdit: (EstadisticasJugador) -> Unit,
    private val onDelete: (EstadisticasJugador) -> Unit
) : ListAdapter<EstadisticasJugador, EstadisticasJugadorAdapter.EstadisticaViewHolder>(DiffCallback()) {

    inner class EstadisticaViewHolder(view: View) : RecyclerView.ViewHolder(view) {

        // Conectamos las vistas manualmente
        private val tvJugador: TextView = view.findViewById(R.id.tvJugador)
        private val tvPartido: TextView = view.findViewById(R.id.tvPartido)
        private val tvMinutos: TextView = view.findViewById(R.id.tvMinutos)
        private val tvGoles: TextView = view.findViewById(R.id.tvGoles)
        private val tvAsistencias: TextView = view.findViewById(R.id.tvAsistencias)
        private val tvAmarillas: TextView = view.findViewById(R.id.tvAmarillas)
        private val tvRojas: TextView = view.findViewById(R.id.tvRojas)

        private val btnEditar: View = view.findViewById(R.id.btnEditar)
        private val btnEliminar: View = view.findViewById(R.id.btnEliminar)

        fun bind(e: EstadisticasJugador) {
            tvJugador.text = "Jugador #${e.idJugador ?: "-"}"
            tvPartido.text = "Partido #${e.idPartido ?: "-"}"
            tvMinutos.text = "Minutos: ${(e.minutosJugados ?: 0)}"
            tvGoles.text = "Goles: ${(e.goles ?: 0)}"
            tvAsistencias.text = "Asistencias: ${(e.asistencias ?: 0)}"
            tvAmarillas.text = "T. Amarillas: ${(e.tarjetasAmarillas ?: 0)}"
            tvRojas.text = "T. Rojas: ${(e.tarjetasRojas ?: 0)}"

            btnEditar.setOnClickListener { onEdit(e) }
            btnEliminar.setOnClickListener { onDelete(e) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EstadisticaViewHolder {
        // Inflamos el nuevo archivo XML
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_estadistica, parent, false)
        return EstadisticaViewHolder(view)
    }

    override fun onBindViewHolder(holder: EstadisticaViewHolder, position: Int) =
        holder.bind(getItem(position))

    class DiffCallback : DiffUtil.ItemCallback<EstadisticasJugador>() {
        override fun areItemsTheSame(a: EstadisticasJugador, b: EstadisticasJugador) =
            a.idEstadistica == b.idEstadistica
        override fun areContentsTheSame(a: EstadisticasJugador, b: EstadisticasJugador) = a == b
    }
}