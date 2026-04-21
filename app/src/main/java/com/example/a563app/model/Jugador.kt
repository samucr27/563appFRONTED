package com.example.app563.model

import com.google.gson.annotations.SerializedName

data class Jugador(
    @SerializedName("idJugador")    val idJugador: Int? = null,
    @SerializedName("nombre")       val nombre: String = "",
    @SerializedName("posicion")     val posicion: String = "",
    @SerializedName("dorsal")       val dorsal: Int? = null,
    @SerializedName("fechaNac")     val fechaNac: String? = null,  // "yyyy-MM-dd"
    @SerializedName("nacionalidad") val nacionalidad: String = "",
    @SerializedName("idEquipo")     val idEquipo: Int? = null
)
