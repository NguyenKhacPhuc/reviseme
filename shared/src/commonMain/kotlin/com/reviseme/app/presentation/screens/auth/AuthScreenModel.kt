package com.reviseme.app.presentation.screens.auth

import cafe.adriel.voyager.core.model.ScreenModel
import cafe.adriel.voyager.core.model.screenModelScope
import com.reviseme.app.di.AppModule
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val email: String = "",
    val password: String = "",
    val isLogin: Boolean = true,
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSuccess: Boolean = false
)

sealed interface AuthIntent {
    data class SetEmail(val email: String) : AuthIntent
    data class SetPassword(val password: String) : AuthIntent
    object ToggleMode : AuthIntent
    object Submit : AuthIntent
    object GoogleSignIn : AuthIntent
    object ClearError : AuthIntent
}

class AuthScreenModel : ScreenModel {

    private val authRepo = AppModule.authRepository

    private val _state = MutableStateFlow(AuthUiState())
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    fun onIntent(intent: AuthIntent) {
        when (intent) {
            is AuthIntent.SetEmail -> _state.update { it.copy(email = intent.email, error = null) }
            is AuthIntent.SetPassword -> _state.update { it.copy(password = intent.password, error = null) }
            is AuthIntent.ToggleMode -> _state.update { it.copy(isLogin = !it.isLogin, error = null) }
            is AuthIntent.ClearError -> _state.update { it.copy(error = null) }
            is AuthIntent.Submit -> submit()
            is AuthIntent.GoogleSignIn -> googleSignIn()
        }
    }

    private fun submit() {
        val current = _state.value
        if (current.email.isBlank() || current.password.isBlank()) {
            _state.update { it.copy(error = "Please fill in all fields") }
            return
        }
        _state.update { it.copy(isLoading = true, error = null) }
        screenModelScope.launch {
            try {
                if (current.isLogin) {
                    authRepo.signIn(current.email.trim(), current.password)
                } else {
                    authRepo.signUp(current.email.trim(), current.password)
                }
                _state.update { it.copy(isLoading = false, isSuccess = true) }
            } catch (e: Exception) {
                _state.update { it.copy(isLoading = false, error = e.message ?: "Authentication failed") }
            }
        }
    }

    private fun googleSignIn() {
        _state.update { it.copy(isLoading = true, error = null) }
        screenModelScope.launch {
            try {
                authRepo.signInWithGoogle()
                _state.update { it.copy(isLoading = false, isSuccess = true) }
            } catch (e: Exception) {
                _state.update { it.copy(isLoading = false, error = e.message ?: "Google sign-in failed") }
            }
        }
    }
}
