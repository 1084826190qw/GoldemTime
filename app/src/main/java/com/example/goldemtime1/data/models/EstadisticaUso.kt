package com.example.goldemtime1.data.models

import kotlinx.serialization.Serializable

@Serializable
data class EstadisticaUso(
    val id: Int? = null,
    val usuario_id: Int,
    val fecha: String,
    val minutos_uso: Int,
    val veces_abierta: Int
)

