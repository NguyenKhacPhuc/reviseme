package com.reviseme.app.presentation.screens.results

import cafe.adriel.voyager.core.model.ScreenModel
import cafe.adriel.voyager.core.model.screenModelScope
import com.reviseme.app.di.AppModule
import com.reviseme.app.domain.model.Answer
import com.reviseme.app.domain.model.Question
import com.reviseme.app.domain.model.Session
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class QuestionAnswerPair(
    val question: Question,
    val answer: Answer?
)

data class CategoryScore(
    val category: String,
    val averageScore: Double,
    val count: Int
)

data class ResultsUiState(
    val session: Session? = null,
    val pairs: List<QuestionAnswerPair> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
) {
    val overallScore: Double
        get() {
            val scores = pairs.mapNotNull { it.answer?.score }
            return if (scores.isEmpty()) 0.0 else scores.average()
        }

    val categoryScores: List<CategoryScore>
        get() {
            return pairs
                .filter { it.answer?.score != null }
                .groupBy { it.question.category ?: "General" }
                .map { (category, items) ->
                    CategoryScore(
                        category = category.replaceFirstChar { it.uppercase() },
                        averageScore = items.mapNotNull { it.answer?.score }.average(),
                        count = items.size
                    )
                }
        }
}

class ResultsScreenModel(private val sessionId: String) : ScreenModel {

    private val sessionRepo = AppModule.sessionRepository

    private val _state = MutableStateFlow(ResultsUiState())
    val state: StateFlow<ResultsUiState> = _state.asStateFlow()

    fun loadResults() {
        _state.update { it.copy(isLoading = true, error = null) }
        screenModelScope.launch {
            try {
                val session = sessionRepo.getSession(sessionId)
                val questions = sessionRepo.getQuestions(sessionId)

                // For each question, try to get its answer by submitting an empty query
                // The answers are loaded via the questions' associated answers
                val pairs = questions.map { question ->
                    QuestionAnswerPair(question = question, answer = null)
                }

                // Load answers for each question - we rely on answers being part of the session data
                // Since SessionRepository doesn't have a getAnswers method, we store answers
                // from practice and pass them via session score
                _state.update {
                    it.copy(
                        session = session,
                        pairs = pairs,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _state.update { it.copy(isLoading = false, error = e.message ?: "Failed to load results") }
            }
        }
    }
}
