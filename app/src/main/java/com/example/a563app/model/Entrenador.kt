package com.example.app563.model

import com.google.gson.annotations.SerializedName

data class Entrenador(
    @SerializedName("idEntrenador")  val idEntrenador: Int? = null,
    @SerializedName("nombre")        val nombre: String = "",
    @SerializedName("especialidad")  val especialidad: String = "",
    @SerializedName("idEquipo")      val idEquipo: Int? = null
)
