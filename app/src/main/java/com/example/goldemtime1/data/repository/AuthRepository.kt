package com.example.goldemtime1.data.repository

import com.example.goldemtime1.data.SupabaseClient
import com.example.goldemtime1.data.models.Usuario
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.gotrue.providers.builtin.Email
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.*

class AuthRepository {

    // SOLUCIÓN: La función ahora devuelve el UUID (String) del nuevo usuario
    suspend fun register(email: String, password: String, nombreUsuario: String, fechaNacimiento: String, genero: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            SupabaseClient.auth.signUpWith(Email) {
                this.email = email
                this.password = password
            }

            val authUserId = SupabaseClient.auth.currentUserOrNull()?.id
                ?: throw IllegalStateException("No se pudo obtener el ID de usuario después del registro.")

            val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val fechaRegistro = dateFormat.format(Date())

            val usuario = Usuario(
                nombre_usuario = nombreUsuario,
                correo = email,
                auth_user_id = authUserId,
                fecha_registro = fechaRegistro,
                fecha_nacimiento = fechaNacimiento,
                genero = genero
            )

            SupabaseClient.postgrest.from("bd_tiktok_usuarios")
                .insert(usuario)

            Result.success(authUserId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // SOLUCIÓN: La función ahora devuelve solo el UUID (String) del usuario
    suspend fun login(email: String, password: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            SupabaseClient.auth.signInWith(Email) {
                this.email = email
                this.password = password
            }
            val authUserId = SupabaseClient.auth.currentUserOrNull()?.id
                ?: throw IllegalStateException("No se pudo obtener el ID de usuario después del inicio de sesión.")
            Result.success(authUserId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun logout(): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            SupabaseClient.auth.signOut()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // SOLUCIÓN: Nueva función para obtener el perfil de usuario desde la BD pública usando el UUID
    suspend fun getUserByAuthId(authId: String): Usuario? = withContext(Dispatchers.IO) {
        try {
            SupabaseClient.postgrest.from("bd_tiktok_usuarios")
                .select { filter { eq("auth_user_id", authId) } }
                .decodeSingleOrNull<Usuario>()
        } catch (e: Exception) {
            null
        }
    }

    // SOLUCIÓN: Nueva función para obtener el ID de autenticación actual
    suspend fun getCurrentAuthId(): String? = withContext(Dispatchers.IO) {
         SupabaseClient.auth.currentUserOrNull()?.id
    }

    suspend fun isLoggedIn(): Boolean = withContext(Dispatchers.IO) {
        try {
            SupabaseClient.auth.currentSessionOrNull() != null
        } catch (e: Exception) {
            false
        }
    }
}