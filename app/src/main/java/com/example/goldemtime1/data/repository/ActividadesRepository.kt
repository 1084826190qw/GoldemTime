package com.example.goldemtime1.data.repository

import com.example.goldemtime1.data.SupabaseClient
import com.example.goldemtime1.data.models.Actividad
import com.example.goldemtime1.data.models.ActividadUsuario
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ActividadesRepository {
    
    suspend fun obtenerTodasLasActividades(): Result<List<Actividad>> = withContext(Dispatchers.IO) {
        try {
            val actividades = SupabaseClient.postgrest.from("bd_tiktok_actividades")
                .select(Columns.ALL)
                .decodeList<Actividad>()
            Result.success(actividades)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun obtenerActividadesDeUsuario(usuarioId: Int): Result<List<ActividadUsuario>> = withContext(Dispatchers.IO) {
        try {
            val actividades = SupabaseClient.postgrest.from("bd_tiktok_actividades_usuario")
                .select(Columns.ALL) {
                    filter {
                        eq("usuario_id", usuarioId)
                    }
                }
                .decodeList<ActividadUsuario>()
            Result.success(actividades)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun registrarActividad(actividadUsuario: ActividadUsuario): Result<ActividadUsuario> = withContext(Dispatchers.IO) {
        try {
            val created = SupabaseClient.postgrest.from("bd_tiktok_actividades_usuario")
                .insert(actividadUsuario)
                .decodeSingle<ActividadUsuario>()
            Result.success(created)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

