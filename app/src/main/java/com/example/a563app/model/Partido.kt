package com.example.a563app.model

import com.google.gson.annotations.SerializedName

data class Partido(
    @SerializedName("idPartido")      val idPartido: Int? = null,
    @SerializedName("fecha")          val fecha: String? = null,  // "yyyy-MM-dd"
    @SerializedName("estadio")        val estadio: String = "",
    @SerializedName("idEquipoLocal")  val idEquipoLocal: Int? = null,
    @SerializedName("idEquipoVisita") val idEquipoVisita: Int? = null,
    @SerializedName("golesLocal")     val golesLocal: Int? = null,
    @SerializedName("golesVisita")    val golesVisita: Int? = null
)
