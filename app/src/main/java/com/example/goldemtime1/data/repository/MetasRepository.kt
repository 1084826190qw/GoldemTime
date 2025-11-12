package com.example.goldemtime1.data.repository

import com.example.goldemtime1.data.SupabaseClient
import com.example.goldemtime1.data.models.Meta
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MetasRepository {
    
    suspend fun obtenerMetasDeUsuario(usuarioId: Int): Result<List<Meta>> = withContext(Dispatchers.IO) {
        try {
            val metas = SupabaseClient.postgrest.from("bd_tiktok_metas")
                .select(Columns.ALL) {
                    filter {
                        eq("usuario_id", usuarioId)
                    }
                }
                .decodeList<Meta>()
            Result.success(metas)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun crearMeta(meta: Meta): Result<Meta> = withContext(Dispatchers.IO) {
        try {
            val created = SupabaseClient.postgrest.from("bd_tiktok_metas")
                .insert(meta)
                .decodeSingle<Meta>()
            Result.success(created)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun actualizarMeta(meta: Meta): Result<Meta> = withContext(Dispatchers.IO) {
        try {
            val updated = SupabaseClient.postgrest.from("bd_tiktok_metas")
                .update(meta) {
                    filter {
                        eq("id", meta.id!!)
                    }
                }
                .decodeSingle<Meta>()
            Result.success(updated)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun eliminarMeta(metaId: Int): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            SupabaseClient.postgrest.from("bd_tiktok_metas")
                .delete {
                    filter {
                        eq("id", metaId)
                    }
                }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

