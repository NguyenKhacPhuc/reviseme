package com.reviseme.app.data.repository

import com.reviseme.app.data.remote.SupabaseClient
import com.reviseme.app.domain.repository.AuthRepository
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.Google
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.user.UserInfo

class AuthRepositoryImpl : AuthRepository {

    private val auth = SupabaseClient.client.auth

    override suspend fun signUp(email: String, password: String) {
        auth.signUpWith(Email) {
            this.email = email
            this.password = password
        }
    }

    override suspend fun signIn(email: String, password: String) {
        auth.signInWith(Email) {
            this.email = email
            this.password = password
        }
    }

    override suspend fun signInWithGoogle() {
        auth.signInWith(Google)
    }

    override suspend fun signOut() {
        auth.signOut()
    }

    override fun currentUser(): UserInfo? {
        return auth.currentUserOrNull()
    }

    override fun isLoggedIn(): Boolean {
        return auth.currentSessionOrNull() != null
    }
}
