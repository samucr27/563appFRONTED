package com.example.a563app.view.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.a563app.model.Partido
import com.example.a563app.model.Equipo
import com.example.a563app.R

class PartidoAdapter(
    private val listaEquipos: List<Equipo>,
    private val onEdit: (Partido) -> Unit,
    private val onDelete: (Partido) -> Unit
) : ListAdapter<Partido, PartidoAdapter.PartidoViewHolder>(DiffCallback()) {

    inner class PartidoViewHolder(view: View) : RecyclerView.ViewHolder(view) {

        private val tvFecha: TextView = view.findViewById(R.id.tvFecha)
        private val tvEstadio: TextView = view.findViewById(R.id.tvEstadio)
        private val tvGolesLocal: TextView = view.findViewById(R.id.tvGolesLocal)
        private val tvGolesVisita: TextView = view.findViewById(R.id.tvGolesVisita)
        private val tvEquipoLocal: TextView = view.findViewById(R.id.tvEquipoLocal)
        private val tvEquipoVisita: TextView = view.findViewById(R.id.tvEquipoVisita)
        private val tvResultadoBadge: TextView = view.findViewById(R.id.tvResultadoBadge)

        private val btnEditar: View = view.findViewById(R.id.btnEditar)
        private val btnEliminar: View = view.findViewById(R.id.btnEliminar)

        fun bind(partido: Partido) {
            val local = partido.golesLocal ?: 0
            val visita = partido.golesVisita ?: 0

            tvFecha.text = partido.fecha ?: "Sin fecha"
            tvEstadio.text = partido.estadio
            tvGolesLocal.text = local.toString()
            tvGolesVisita.text = visita.toString()

            val eqLocal = listaEquipos.find { it.idEquipo == partido.idEquipoLocal }
            val eqVisita = listaEquipos.find { it.idEquipo == partido.idEquipoVisita }

            tvEquipoLocal.text = eqLocal?.nombre ?: "Desconocido"
            tvEquipoVisita.text = eqVisita?.nombre ?: "Desconocido"

            tvGolesLocal.setTextColor(tvEquipoLocal.currentTextColor)
            tvGolesVisita.setTextColor(tvEquipoVisita.currentTextColor)

            when {
                local > visita -> {
                    tvGolesLocal.setTextColor(Color.parseColor("#00E676"))
                    tvResultadoBadge.text = "LOCAL GANA"
                    tvResultadoBadge.setTextColor(Color.parseColor("#00E676"))
                }
                visita > local -> {
                    tvGolesVisita.setTextColor(Color.parseColor("#00E676"))
                    tvResultadoBadge.text = "VISITA GANA"
                    tvResultadoBadge.setTextColor(Color.parseColor("#00E676"))
                }
                else -> {
                    tvResultadoBadge.text = "EMPATE"
                    tvResultadoBadge.setTextColor(Color.parseColor("#FFB300"))
                }
            }

            btnEditar.setOnClickListener { onEdit(partido) }
            btnEliminar.setOnClickListener { onDelete(partido) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PartidoViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_partido, parent, false)
        return PartidoViewHolder(view)
    }

    override fun onBindViewHolder(holder: PartidoViewHolder, position: Int) =
        holder.bind(getItem(position))

    class DiffCallback : DiffUtil.ItemCallback<Partido>() {
        override fun areItemsTheSame(a: Partido, b: Partido) = a.idPartido == b.idPartido
        override fun areContentsTheSame(a: Partido, b: Partido) = a == b
    }
}