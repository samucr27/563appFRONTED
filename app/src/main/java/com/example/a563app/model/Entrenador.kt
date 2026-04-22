package com.example.a563app.model

import com.google.gson.annotations.SerializedName

data class Entrenador(
    @SerializedName("idEntrenador")  val idEntrenador: Int? = null,
    @SerializedName("nombre")        val nombre: String = "",
    @SerializedName("especialidad")  val especialidad: String = "",
    @SerializedName("idEquipo")      val idEquipo: Int? = null
)
