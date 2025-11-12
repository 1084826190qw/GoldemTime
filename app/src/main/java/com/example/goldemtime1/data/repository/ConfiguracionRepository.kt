package com.example.goldemtime1.data.repository

import com.example.goldemtime1.data.SupabaseClient
import com.example.goldemtime1.data.models.ConfiguracionLimites
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ConfiguracionRepository {

    // SOLUCIÓN: Cambiar el tipo de usuarioId de Int a String (UUID)
    suspend fun obtenerConfiguracion(usuarioId: String): Result<ConfiguracionLimites?> = withContext(Dispatchers.IO) {
        try {
            val configuracion = SupabaseClient.postgrest.from("configuracion_limites")
                .select { filter { eq("usuario_id", usuarioId) } }
                .decodeSingleOrNull<ConfiguracionLimites>()
            Result.success(configuracion)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun actualizarConfiguracion(configuracion: ConfiguracionLimites): Result<ConfiguracionLimites> = withContext(Dispatchers.IO) {
        try {
            val actualizada = SupabaseClient.postgrest.from("configuracion_limites")
                .update(configuracion) {
                    // Aquí también usamos el UUID para el filtro
                    filter { eq("usuario_id", configuracion.usuarioId) }
                    select()
                }
                .decodeSingle<ConfiguracionLimites>()
            Result.success(actualizada)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // SOLUCIÓN: Cambiar el tipo de usuarioId de Int a String (UUID)
    suspend fun crearConfiguracionInicial(usuarioId: String): Result<ConfiguracionLimites> = withContext(Dispatchers.IO) {
        try {
            val nuevaConfig = ConfiguracionLimites(usuarioId = usuarioId)
            val creada = SupabaseClient.postgrest.from("configuracion_limites")
                .insert(nuevaConfig) {
                    select()
                }
                .decodeSingle<ConfiguracionLimites>()
            Result.success(creada)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}