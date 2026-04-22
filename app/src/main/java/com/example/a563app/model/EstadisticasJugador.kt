package com.example.a563app.model

import com.google.gson.annotations.SerializedName

data class EstadisticasJugador(
    @SerializedName("idEstadistica")      val idEstadistica: Int? = null,
    @SerializedName("idJugador")          val idJugador: Int? = null,
    @SerializedName("idPartido")          val idPartido: Int? = null,
    @SerializedName("minutosJugados")     val minutosJugados: Int? = null,
    @SerializedName("goles")             val goles: Int? = null,
    @SerializedName("asistencias")       val asistencias: Int? = null,
    @SerializedName("tarjetasAmarillas") val tarjetasAmarillas: Int? = null,
    @SerializedName("tarjetasRojas")     val tarjetasRojas: Int? = null
)
