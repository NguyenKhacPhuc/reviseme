package com.reviseme.app.presentation.screens.history

import cafe.adriel.voyager.core.model.ScreenModel
import cafe.adriel.voyager.core.model.screenModelScope
import com.reviseme.app.di.AppModule
import com.reviseme.app.domain.model.Session
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HistoryUiState(
    val sessions: List<Session> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

class HistoryScreenModel : ScreenModel {

    private val sessionRepo = AppModule.sessionRepository

    private val _state = MutableStateFlow(HistoryUiState())
    val state: StateFlow<HistoryUiState> = _state.asStateFlow()

    fun loadSessions() {
        _state.update { it.copy(isLoading = true, error = null) }
        screenModelScope.launch {
            try {
                val sessions = sessionRepo.getSessions()
                _state.update { it.copy(sessions = sessions, isLoading = false) }
            } catch (e: Exception) {
                _state.update { it.copy(isLoading = false, error = e.message ?: "Failed to load history") }
            }
        }
    }
}
