package com.example.goldemtime1.data.repository

import com.example.goldemtime1.data.SupabaseClient
import com.example.goldemtime1.data.models.EstadisticaUso
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.*

class EstadisticasRepository {
    
    suspend fun getEstadisticasPorUsuario(usuarioId: Int): Result<List<EstadisticaUso>> = withContext(Dispatchers.IO) {
        try {
            val estadisticas = SupabaseClient.postgrest.from("bd_tiktok_estadisticas_uso")
                .select(Columns.ALL) {
                    filter {
                        eq("usuario_id", usuarioId)
                    }
                }
                .decodeList<EstadisticaUso>()
            Result.success(estadisticas)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getEstadisticaHoy(usuarioId: Int): Result<EstadisticaUso?> = withContext(Dispatchers.IO) {
        try {
            val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val hoy = dateFormat.format(Date())
            val estadisticas = SupabaseClient.postgrest.from("bd_tiktok_estadisticas_uso")
                .select(Columns.ALL) {
                    filter {
                        eq("usuario_id", usuarioId)
                        eq("fecha", hoy)
                    }
                }
                .decodeList<EstadisticaUso>()
            Result.success(estadisticas.firstOrNull())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun crearOActualizarEstadistica(estadistica: EstadisticaUso): Result<EstadisticaUso> = withContext(Dispatchers.IO) {
        try {
            val estadisticaExistente = getEstadisticaHoy(estadistica.usuario_id).getOrNull()
            
            if (estadisticaExistente != null) {
                // Update existing
                val updated = SupabaseClient.postgrest.from("bd_tiktok_estadisticas_uso")
                    .update(estadistica) {
                        filter {
                            eq("id", estadisticaExistente.id!!)
                        }
                    }
                    .decodeSingle<EstadisticaUso>()
                Result.success(updated)
            } else {
                // Create new
                val created = SupabaseClient.postgrest.from("bd_tiktok_estadisticas_uso")
                    .insert(estadistica)
                    .decodeSingle<EstadisticaUso>()
                Result.success(created)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun registrarTiempoUso(usuarioId: Int, minutos: Int): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val hoy = dateFormat.format(Date())
            val estadisticaHoy = getEstadisticaHoy(usuarioId).getOrNull()
            
            val nuevaEstadistica = if (estadisticaHoy != null) {
                estadisticaHoy.copy(
                    minutos_uso = estadisticaHoy.minutos_uso + minutos,
                    veces_abierta = estadisticaHoy.veces_abierta + 1
                )
            } else {
                EstadisticaUso(
                    usuario_id = usuarioId,
                    fecha = hoy,
                    minutos_uso = minutos,
                    veces_abierta = 1
                )
            }
            
            crearOActualizarEstadistica(nuevaEstadistica)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun obtenerEstadisticasSemana(usuarioId: Int): Result<List<EstadisticaUso>> = withContext(Dispatchers.IO) {
        try {
            val calendar = Calendar.getInstance()
            calendar.add(Calendar.DAY_OF_YEAR, -7)
            val unaSemanaAtras = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(calendar.time)

            val stats = SupabaseClient.postgrest.from("bd_tiktok_estadisticas_uso")
                .select {
                    filter {
                        eq("usuario_id", usuarioId)
                        gte("fecha", unaSemanaAtras)
                    }
                }
                .decodeList<EstadisticaUso>()
            Result.success(stats)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
