package com.example.goldemtime1.data.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ConfiguracionLimites(
    @SerialName("id")
    val id: Int? = null,
    // SOLUCIÓN: Cambiar el tipo de Int a String para que coincida con el UUID de Supabase
    @SerialName("usuario_id")
    val usuarioId: String,

    @SerialName("limite_lunes")
    val limiteLunes: Int? = 60,
    @SerialName("bloqueo_inicio_lunes")
    val bloqueoInicioLunes: String? = null, // Formato HH:mm
    @SerialName("bloqueo_fin_lunes")
    val bloqueoFinLunes: String? = null,

    @SerialName("limite_martes")
    val limiteMartes: Int? = 60,
    @SerialName("bloqueo_inicio_martes")
    val bloqueoInicioMartes: String? = null,
    @SerialName("bloqueo_fin_martes")
    val bloqueoFinMartes: String? = null,

    @SerialName("limite_miercoles")
    val limiteMiercoles: Int? = 60,
    @SerialName("bloqueo_inicio_miercoles")
    val bloqueoInicioMiercoles: String? = null,
    @SerialName("bloqueo_fin_miercoles")
    val bloqueoFinMiercoles: String? = null,

    @SerialName("limite_jueves")
    val limiteJueves: Int? = 60,
    @SerialName("bloqueo_inicio_jueves")
    val bloqueoInicioJueves: String? = null,
    @SerialName("bloqueo_fin_jueves")
    val bloqueoFinJueves: String? = null,

    @SerialName("limite_viernes")
    val limiteViernes: Int? = 60,
    @SerialName("bloqueo_inicio_viernes")
    val bloqueoInicioViernes: String? = null,
    @SerialName("bloqueo_fin_viernes")
    val bloqueoFinViernes: String? = null,

    @SerialName("limite_sabado")
    val limiteSabado: Int? = 60,
    @SerialName("bloqueo_inicio_sabado")
    val bloqueoInicioSabado: String? = null,
    @SerialName("bloqueo_fin_sabado")
    val bloqueoFinSabado: String? = null,

    @SerialName("limite_domingo")
    val limiteDomingo: Int? = 60,
    @SerialName("bloqueo_inicio_domingo")
    val bloqueoInicioDomingo: String? = null,
    @SerialName("bloqueo_fin_domingo")
    val bloqueoFinDomingo: String? = null
)
