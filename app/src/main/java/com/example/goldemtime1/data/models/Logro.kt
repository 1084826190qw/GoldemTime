package com.example.goldemtime1.data.models

import kotlinx.serialization.Serializable

@Serializable
data class Logro(
    val id: Int? = null,
    val titulo: String,
    val descripcion: String? = null,
    val puntos: Int
)

@Serializable
data class LogroUsuario(
    val id: Int? = null,
    val usuario_id: Int,
    val logro_id: Int,
    val fecha_desbloqueo: String? = null
)

