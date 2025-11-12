package com.example.goldemtime1.data.models

import kotlinx.serialization.Serializable

@Serializable
data class Meta(
    val id: Int? = null,
    val usuario_id: Int,
    val tipo: String,
    val minutos_objetivo: Int,
    val fecha_inicio: String,
    val fecha_fin: String? = null,
    val estado: String? = null
)

