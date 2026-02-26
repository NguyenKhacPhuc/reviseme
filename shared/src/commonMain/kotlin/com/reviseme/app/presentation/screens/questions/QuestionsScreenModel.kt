package com.reviseme.app.presentation.screens.questions

import cafe.adriel.voyager.core.model.ScreenModel
import cafe.adriel.voyager.core.model.screenModelScope
import com.reviseme.app.di.AppModule
import com.reviseme.app.domain.model.Question
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class QuestionsUiState(
    val questions: List<Question> = emptyList(),
    val selectedFilter: String = "All",
    val isLoading: Boolean = false,
    val error: String? = null
) {
    val filteredQuestions: List<Question>
        get() = if (selectedFilter == "All") questions
        else questions.filter { it.category?.lowercase() == selectedFilter.lowercase() }
}

class QuestionsScreenModel(private val sessionId: String) : ScreenModel {

    private val sessionRepo = AppModule.sessionRepository

    private val _state = MutableStateFlow(QuestionsUiState())
    val state: StateFlow<QuestionsUiState> = _state.asStateFlow()

    fun loadQuestions() {
        _state.update { it.copy(isLoading = true, error = null) }
        screenModelScope.launch {
            try {
                val questions = sessionRepo.getQuestions(sessionId)
                _state.update { it.copy(questions = questions, isLoading = false) }
            } catch (e: Exception) {
                _state.update { it.copy(isLoading = false, error = e.message ?: "Failed to load questions") }
            }
        }
    }

    fun setFilter(filter: String) {
        _state.update { it.copy(selectedFilter = filter) }
    }
}
