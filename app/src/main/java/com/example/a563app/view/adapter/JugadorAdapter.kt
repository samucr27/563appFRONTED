package com.example.app563.view.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.app563.model.Jugador

// El import clave de tus recursos
import com.example.a563app.R

class JugadorAdapter(
    private val onEdit: (Jugador) -> Unit,
    private val onDelete: (Jugador) -> Unit
) : ListAdapter<Jugador, JugadorAdapter.JugadorViewHolder>(DiffCallback()) {

    inner class JugadorViewHolder(view: View) : RecyclerView.ViewHolder(view) {

        // Conectamos las vistas a la antigua
        private val tvDorsal: TextView = view.findViewById(R.id.tvDorsal)
        private val tvNombre: TextView = view.findViewById(R.id.tvNombre)
        private val tvPosicion: TextView = view.findViewById(R.id.tvPosicion)
        private val tvNacionalidad: TextView = view.findViewById(R.id.tvNacionalidad)

        private val btnEditar: View = view.findViewById(R.id.btnEditar)
        private val btnEliminar: View = view.findViewById(R.id.btnEliminar)

        fun bind(jugador: Jugador) {
            tvDorsal.text = jugador.dorsal?.toString() ?: "-"
            tvNombre.text = jugador.nombre
            tvPosicion.text = jugador.posicion.uppercase()
            tvNacionalidad.text = jugador.nacionalidad

            btnEditar.setOnClickListener { onEdit(jugador) }
            btnEliminar.setOnClickListener { onDelete(jugador) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): JugadorViewHolder {
        // Inflamos el diseño de item_jugador.xml
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_jugador, parent, false)
        return JugadorViewHolder(view)
    }

    override fun onBindViewHolder(holder: JugadorViewHolder, position: Int) =
        holder.bind(getItem(position))

    class DiffCallback : DiffUtil.ItemCallback<Jugador>() {
        override fun areItemsTheSame(a: Jugador, b: Jugador) = a.idJugador == b.idJugador
        override fun areContentsTheSame(a: Jugador, b: Jugador) = a == b
    }
}