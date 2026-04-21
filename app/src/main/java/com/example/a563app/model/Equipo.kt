package com.example.app563.model

import com.google.gson.annotations.SerializedName

data class Equipo(
    @SerializedName("idEquipo")   val idEquipo: Int? = null,
    @SerializedName("nombre")     val nombre: String = "",
    @SerializedName("ciudad")     val ciudad: String = "",
    @SerializedName("fundacion")  val fundacion: String? = null  // "yyyy-MM-dd"
)
