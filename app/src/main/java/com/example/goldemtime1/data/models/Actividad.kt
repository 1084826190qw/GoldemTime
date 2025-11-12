package com.example.goldemtime1.data.models

import kotlinx.serialization.Serializable

@Serializable
data class Actividad(
    val id: Int? = null,
    val nombre: String,
    val descripcion: String? = null,
    val categoria: String? = null,
    val duracion_minutos: Int? = null
)

@Serializable
data class ActividadUsuario(
    val id: Int? = null,
    val usuario_id: Int,
    val actividad_id: Int,
    val fecha_realizacion: String,
    val satisfaccion: Int? = null
)

