package com.reviseme.app.presentation.screens.practice

import cafe.adriel.voyager.core.model.ScreenModel
import cafe.adriel.voyager.core.model.screenModelScope
import com.reviseme.app.di.AppModule
import com.reviseme.app.domain.model.Answer
import com.reviseme.app.domain.model.Question
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PracticeUiState(
    val questions: List<Question> = emptyList(),
    val currentIndex: Int = 0,
    val currentAnswer: String = "",
    val isSubmitting: Boolean = false,
    val isLoading: Boolean = false,
    val currentFeedback: String? = null,
    val currentScore: Int? = null,
    val answers: List<Answer> = emptyList(),
    val error: String? = null,
    val isComplete: Boolean = false
) {
    val currentQuestion: Question? get() = questions.getOrNull(currentIndex)
    val totalQuestions: Int get() = questions.size
    val isLastQuestion: Boolean get() = currentIndex >= questions.size - 1
    val hasSubmittedCurrent: Boolean get() = currentFeedback != null
}

sealed interface PracticeIntent {
    data class SetAnswer(val text: String) : PracticeIntent
    object SubmitAnswer : PracticeIntent
    object NextQuestion : PracticeIntent
}

class PracticeScreenModel(
    private val sessionId: String,
    initialIndex: Int = 0
) : ScreenModel {

    private val sessionRepo = AppModule.sessionRepository

    private val _state = MutableStateFlow(PracticeUiState(currentIndex = initialIndex))
    val state: StateFlow<PracticeUiState> = _state.asStateFlow()

    fun loadQuestions() {
        _state.update { it.copy(isLoading = true) }
        screenModelScope.launch {
            try {
                val questions = sessionRepo.getQuestions(sessionId)
                _state.update { it.copy(questions = questions, isLoading = false) }
            } catch (e: Exception) {
                _state.update { it.copy(isLoading = false, error = e.message ?: "Failed to load questions") }
            }
        }
    }

    fun onIntent(intent: PracticeIntent) {
        when (intent) {
            is PracticeIntent.SetAnswer -> _state.update { it.copy(currentAnswer = intent.text) }
            is PracticeIntent.SubmitAnswer -> submitAnswer()
            is PracticeIntent.NextQuestion -> nextQuestion()
        }
    }

    private fun submitAnswer() {
        val current = _state.value
        val question = current.currentQuestion ?: return
        if (current.currentAnswer.isBlank()) return

        _state.update { it.copy(isSubmitting = true, error = null) }
        screenModelScope.launch {
            try {
                // Submit the answer
                val answer = sessionRepo.submitAnswer(question.id, current.currentAnswer)
                // Evaluate it
                val evaluated = sessionRepo.evaluateAnswer(answer.id)

                _state.update {
                    it.copy(
                        isSubmitting = false,
                        currentFeedback = evaluated.feedback,
                        currentScore = evaluated.score,
                        answers = it.answers + evaluated
                    )
                }
            } catch (e: Exception) {
                _state.update { it.copy(isSubmitting = false, error = e.message ?: "Failed to submit answer") }
            }
        }
    }

    private fun nextQuestion() {
        val current = _state.value
        if (current.isLastQuestion) {
            // Calculate overall score and update session
            val avgScore = current.answers.mapNotNull { it.score }.average()
            screenModelScope.launch {
                try {
                    sessionRepo.updateSessionScore(sessionId, avgScore)
                } catch (_: Exception) {
                    // Non-critical, proceed anyway
                }
            }
            _state.update { it.copy(isComplete = true) }
        } else {
            _state.update {
                it.copy(
                    currentIndex = it.currentIndex + 1,
                    currentAnswer = "",
                    currentFeedback = null,
                    currentScore = null
                )
            }
        }
    }
}
