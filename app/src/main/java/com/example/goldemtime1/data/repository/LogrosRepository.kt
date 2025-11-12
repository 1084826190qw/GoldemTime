package com.example.goldemtime1.data.repository

import com.example.goldemtime1.data.SupabaseClient
import com.example.goldemtime1.data.models.Logro
import com.example.goldemtime1.data.models.LogroUsuario
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.*

class LogrosRepository {
    
    suspend fun obtenerTodosLosLogros(): Result<List<Logro>> = withContext(Dispatchers.IO) {
        try {
            val logros = SupabaseClient.postgrest.from("bd_tiktok_logros")
                .select(Columns.ALL)
                .decodeList<Logro>()
            Result.success(logros)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun obtenerLogrosDeUsuario(usuarioId: Int): Result<List<LogroUsuario>> = withContext(Dispatchers.IO) {
        try {
            val logrosUsuario = SupabaseClient.postgrest.from("bd_tiktok_logros_usuario")
                .select(Columns.ALL) {
                    filter {
                        eq("usuario_id", usuarioId)
                    }
                }
                .decodeList<LogroUsuario>()
            Result.success(logrosUsuario)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun desbloquearLogro(usuarioId: Int, logroId: Int): Result<LogroUsuario> = withContext(Dispatchers.IO) {
        try {
            val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val fechaDesbloqueo = dateFormat.format(Date())
            
            val logroUsuario = LogroUsuario(
                usuario_id = usuarioId,
                logro_id = logroId,
                fecha_desbloqueo = fechaDesbloqueo
            )
            
            val created = SupabaseClient.postgrest.from("bd_tiktok_logros_usuario")
                .insert(logroUsuario)
                .decodeSingle<LogroUsuario>()
            Result.success(created)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun verificarSiLogroExiste(usuarioId: Int, logroId: Int): Boolean = withContext(Dispatchers.IO) {
        try {
            val logros = SupabaseClient.postgrest.from("bd_tiktok_logros_usuario")
                .select(Columns.ALL) {
                    filter {
                        eq("usuario_id", usuarioId)
                        eq("logro_id", logroId)
                    }
                }
                .decodeList<LogroUsuario>()
            logros.isNotEmpty()
        } catch (e: Exception) {
            false
        }
    }
}

