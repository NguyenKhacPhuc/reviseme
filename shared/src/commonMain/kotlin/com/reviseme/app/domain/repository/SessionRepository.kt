package com.reviseme.app.domain.repository

import com.reviseme.app.domain.model.Answer
import com.reviseme.app.domain.model.Question
import com.reviseme.app.domain.model.Session

interface SessionRepository {
    suspend fun createSession(jdId: String, cvId: String?): Session
    suspend fun getSessions(): List<Session>
    suspend fun getSession(id: String): Session
    suspend fun generateQuestions(sessionId: String)
    suspend fun getQuestions(sessionId: String): List<Question>
    suspend fun submitAnswer(questionId: String, content: String): Answer
    suspend fun evaluateAnswer(answerId: String): Answer
    suspend fun updateSessionScore(sessionId: String, score: Double)
}
