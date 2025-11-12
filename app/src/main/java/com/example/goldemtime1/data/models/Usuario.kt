package com.example.goldemtime1.data.models

import kotlinx.serialization.Serializable

@Serializable
data class Usuario(
    val id: Int? = null,
    val nombre_usuario: String,
    val correo: String,
    val auth_user_id: String? = null,
    val fecha_registro: String,
    val fecha_nacimiento: String? = null,
    val genero: String? = null,
    val created_at: String? = null,
    val updated_at: String? = null
)
