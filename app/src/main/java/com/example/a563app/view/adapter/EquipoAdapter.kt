package com.example.a563app.view.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.a563app.model.Entrenador
import com.example.a563app.model.Equipo
import com.example.a563app.model.Jugador
import com.example.a563app.R

class EquipoAdapter(
    private val onEdit: (Equipo) -> Unit,
    private val onDelete: (Equipo) -> Unit
) : ListAdapter<Equipo, EquipoAdapter.EquipoViewHolder>(DiffCallback()) {

    private var jugadores: List<Jugador> = emptyList()
    private var entrenadores: List<Entrenador> = emptyList()

    fun setJugadores(lista: List<Jugador>) { jugadores = lista; notifyDataSetChanged() }
    fun setEntrenadores(lista: List<Entrenador>) { entrenadores = lista; notifyDataSetChanged() }

    inner class EquipoViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val tvAvatar: TextView = view.findViewById(R.id.tvAvatar)
        private val tvNombre: TextView = view.findViewById(R.id.tvNombre)
        private val tvCiudad: TextView = view.findViewById(R.id.tvCiudad)
        private val tvFundacion: TextView = view.findViewById(R.id.tvFundacion)
        private val tvDT: TextView = view.findViewById(R.id.tvDT)
        private val tvJugadores: TextView = view.findViewById(R.id.tvJugadores)
        private val btnEditar: View = view.findViewById(R.id.btnEditar)
        private val btnEliminar: View = view.findViewById(R.id.btnEliminar)

        fun bind(equipo: Equipo) {
            tvAvatar.text = equipo.nombre
                .split(" ").take(2)
                .joinToString("") { it.first().uppercase() }.take(2)

            tvNombre.text = equipo.nombre
            tvCiudad.text = "📍 ${equipo.ciudad}"
            tvFundacion.text = equipo.fundacion?.take(4) ?: "Sin año"

            // DT del equipo
            val dt = entrenadores.firstOrNull { it.idEquipo == equipo.idEquipo }
            tvDT.text = dt?.nombre ?: "Sin entrenador"

            // Jugadores del equipo
            val plantilla = jugadores.filter { it.idEquipo == equipo.idEquipo }
            tvJugadores.text = if (plantilla.isEmpty()) "Sin jugadores"
            else plantilla.joinToString(", ") { "${it.dorsal ?: "-"} ${it.nombre}" }

            btnEditar.setOnClickListener { onEdit(equipo) }
            btnEliminar.setOnClickListener { onDelete(equipo) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        EquipoViewHolder(LayoutInflater.from(parent.context).inflate(R.layout.item_equipo, parent, false))

    override fun onBindViewHolder(holder: EquipoViewHolder, position: Int) =
        holder.bind(getItem(position))

    class DiffCallback : DiffUtil.ItemCallback<Equipo>() {
        override fun areItemsTheSame(a: Equipo, b: Equipo) = a.idEquipo == b.idEquipo
        override fun areContentsTheSame(a: Equipo, b: Equipo) = a == b
    }
}