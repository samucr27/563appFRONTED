package com.example.app563.view.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.a563app.databinding.ItemEquipoBinding
import com.example.app563.model.Equipo

class EquipoAdapter(
    private val onEdit: (Equipo) -> Unit,
    private val onDelete: (Equipo) -> Unit
) : ListAdapter<Equipo, EquipoAdapter.EquipoViewHolder>(DiffCallback()) {

    inner class EquipoViewHolder(private val b: ItemEquipoBinding) :
        RecyclerView.ViewHolder(b.root) {

        fun bind(equipo: Equipo) {
            // Avatar: primeras 2 letras del nombre en mayúscula
            b.tvAvatar.text = equipo.nombre
                .split(" ")
                .take(2)
                .joinToString("") { it.first().uppercase() }
                .take(2)

            b.tvNombre.text = equipo.nombre
            b.tvCiudad.text = equipo.ciudad
            b.tvFundacion.text = equipo.fundacion ?: "Sin año"
            b.btnEditar.setOnClickListener { onEdit(equipo) }
            b.btnEliminar.setOnClickListener { onDelete(equipo) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EquipoViewHolder {
        val b = ItemEquipoBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return EquipoViewHolder(b)
    }

    override fun onBindViewHolder(holder: EquipoViewHolder, position: Int) =
        holder.bind(getItem(position))

    class DiffCallback : DiffUtil.ItemCallback<Equipo>() {
        override fun areItemsTheSame(a: Equipo, b: Equipo) = a.idEquipo == b.idEquipo
        override fun areContentsTheSame(a: Equipo, b: Equipo) = a == b
    }
}
