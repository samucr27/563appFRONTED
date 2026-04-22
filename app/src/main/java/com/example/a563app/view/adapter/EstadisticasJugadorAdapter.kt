package com.example.a563app.view.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.a563app.model.EstadisticasJugador
import com.example.a563app.model.Jugador // Asegúrate de importar el modelo Jugador
import com.example.a563app.R

class EstadisticasJugadorAdapter(
    private val listaJugadores: List<Jugador>, // Recibimos el "diccionario" de jugadores
    private val onEdit: (EstadisticasJugador) -> Unit,
    private val onDelete: (EstadisticasJugador) -> Unit
) : ListAdapter<EstadisticasJugador, EstadisticasJugadorAdapter.EstadisticaViewHolder>(DiffCallback()) {

    inner class EstadisticaViewHolder(view: View) : RecyclerView.ViewHolder(view) {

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
            val jugador = listaJugadores.find { it.idJugador == e.idJugador }

            tvJugador.text = jugador?.nombre ?: "Jugador Desconocido"

            tvPartido.text = "Partido #${e.idPartido ?: "-"}"

            tvMinutos.text = "⏱ ${e.minutosJugados ?: 0} min"
            tvGoles.text = "⚽ ${e.goles ?: 0}"
            tvAsistencias.text = "🅰 ${e.asistencias ?: 0}"
            tvAmarillas.text = "🟡 ${e.tarjetasAmarillas ?: 0}"
            tvRojas.text = "🔴 ${e.tarjetasRojas ?: 0}"

            btnEditar.setOnClickListener { onEdit(e) }
            btnEliminar.setOnClickListener { onDelete(e) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EstadisticaViewHolder {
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