package com.example.a563app.view.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.a563app.model.Entrenador

import com.example.a563app.R

class EntrenadorAdapter(
    private val onEdit: (Entrenador) -> Unit,
    private val onDelete: (Entrenador) -> Unit
) : ListAdapter<Entrenador, EntrenadorAdapter.EntrenadorViewHolder>(DiffCallback()) {

    inner class EntrenadorViewHolder(view: View) : RecyclerView.ViewHolder(view) {

        private val tvAvatar: TextView = view.findViewById(R.id.tvAvatar)
        private val tvNombre: TextView = view.findViewById(R.id.tvNombre)
        private val tvEspecialidad: TextView = view.findViewById(R.id.tvEspecialidad)

        private val btnEditar: View = view.findViewById(R.id.btnEditar)
        private val btnEliminar: View = view.findViewById(R.id.btnEliminar)

        fun bind(entrenador: Entrenador) {
            // Avatar 2 iniciales
            tvAvatar.text = entrenador.nombre
                .split(" ")
                .take(2)
                .joinToString("") { it.first().uppercase() }
                .take(2)

            tvNombre.text = entrenador.nombre
            tvEspecialidad.text = entrenador.especialidad

            btnEditar.setOnClickListener { onEdit(entrenador) }
            btnEliminar.setOnClickListener { onDelete(entrenador) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EntrenadorViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_entrenador, parent, false)
        return EntrenadorViewHolder(view)
    }

    override fun onBindViewHolder(holder: EntrenadorViewHolder, position: Int) =
        holder.bind(getItem(position))

    class DiffCallback : DiffUtil.ItemCallback<Entrenador>() {
        override fun areItemsTheSame(a: Entrenador, b: Entrenador) = a.idEntrenador == b.idEntrenador
        override fun areContentsTheSame(a: Entrenador, b: Entrenador) = a == b
    }
}