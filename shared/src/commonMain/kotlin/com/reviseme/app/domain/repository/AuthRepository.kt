package com.reviseme.app.domain.repository

import io.github.jan.supabase.auth.user.UserInfo

interface AuthRepository {
    suspend fun signUp(email: String, password: String)
    suspend fun signIn(email: String, password: String)
    suspend fun signInWithGoogle()
    suspend fun signOut()
    fun currentUser(): UserInfo?
    fun isLoggedIn(): Boolean
}
