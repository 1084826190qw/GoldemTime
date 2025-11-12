package com.example.goldemtime1.data

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.gotrue.Auth
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.postgrest

object SupabaseClient {
    private const val SUPABASE_URL = "https://nxotzjuxpkhrixeatwtv.supabase.co"
    private const val SUPABASE_ANON_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6Im54b3R6anV4cGtocml4ZWF0d3R2Iiwicm9sZSI6ImFub24iLCJpYXQiOjE3NjIwOTM5MjYsImV4cCI6MjA3NzY2OTkyNn0.vWoTzpj930eFQlyTeFozgpBVeiFXjoTuUt2-wN8bpnk"

    val client: SupabaseClient = createSupabaseClient(
        supabaseUrl = SUPABASE_URL,
        supabaseKey = SUPABASE_ANON_KEY
    ) {
        // Instala los plugins de Supabase.
        install(Auth)
        install(Postgrest)
    }
    
    val postgrest get() = client.postgrest
    val auth get() = client.auth
}
