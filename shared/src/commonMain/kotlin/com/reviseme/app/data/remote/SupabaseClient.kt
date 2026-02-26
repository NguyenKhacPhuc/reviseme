package com.reviseme.app.data.remote

import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.functions.Functions
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.storage.Storage

object SupabaseClient {
    val client = createSupabaseClient(
        supabaseUrl = "https://gqedjehqxijaxsrqmduk.supabase.co",
        supabaseKey = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImdxZWRqZWhxeGlqYXhzcnFtZHVrIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NzE4NjY1MzMsImV4cCI6MjA4NzQ0MjUzM30.D-fVL5cnMaEtNA5qLZPnXDlNcofJe2c0hIa-6STrAj4"
    ) {
        install(Auth)
        install(Postgrest)
        install(Storage)
        install(Functions)
    }
}
