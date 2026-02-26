package com.reviseme.app.data.repository

import com.reviseme.app.data.remote.SupabaseClient
import com.reviseme.app.data.remote.dto.AnswerDto
import com.reviseme.app.data.remote.dto.QuestionDto
import com.reviseme.app.data.remote.dto.SessionDto
import com.reviseme.app.data.remote.dto.toDomain
import com.reviseme.app.domain.model.Answer
import com.reviseme.app.domain.model.Question
import com.reviseme.app.domain.model.Session
import com.reviseme.app.domain.repository.SessionRepository
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.functions.functions
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class SessionRepositoryImpl : SessionRepository {

    private val client = SupabaseClient.client

    override suspend fun createSession(jdId: String, cvId: String?): Session {
        val userId = client.auth.currentUserOrNull()?.id
            ?: throw IllegalStateException("User not authenticated")

        val dto = SessionDto(
            jdId = jdId,
            cvId = cvId,
            userId = userId
        )

        val inserted = client.from("sessions")
            .insert(dto) {
                select()
            }
            .decodeSingle<SessionDto>()

        return inserted.toDomain()
    }

    override suspend fun getSessions(): List<Session> {
        return client.from("sessions")
            .select {
                order("created_at", Order.DESCENDING)
            }
            .decodeList<SessionDto>()
            .map { it.toDomain() }
    }

    override suspend fun getSession(id: String): Session {
        return client.from("sessions")
            .select {
                filter {
                    eq("id", id)
                }
            }
            .decodeSingle<SessionDto>()
            .toDomain()
    }

    override suspend fun generateQuestions(sessionId: String) {
        val body = buildJsonObject {
            put("session_id", sessionId)
        }
        client.functions.invoke("generate-questions", body)
    }

    override suspend fun getQuestions(sessionId: String): List<Question> {
        return client.from("questions")
            .select {
                filter {
                    eq("session_id", sessionId)
                }
                order("ordinal", Order.ASCENDING)
            }
            .decodeList<QuestionDto>()
            .map { it.toDomain() }
    }

    override suspend fun submitAnswer(questionId: String, content: String): Answer {
        val dto = AnswerDto(
            questionId = questionId,
            content = content
        )

        val inserted = client.from("answers")
            .insert(dto) {
                select()
            }
            .decodeSingle<AnswerDto>()

        // Trigger evaluation via Edge Function
        val body = buildJsonObject {
            put("answer_id", inserted.id)
        }
        client.functions.invoke("evaluate-answer", body)

        // Re-fetch to get evaluation results
        return client.from("answers")
            .select {
                filter {
                    eq("id", inserted.id)
                }
            }
            .decodeSingle<AnswerDto>()
            .toDomain()
    }

    override suspend fun evaluateAnswer(answerId: String): Answer {
        val body = buildJsonObject {
            put("answer_id", answerId)
        }
        client.functions.invoke("evaluate-answer", body)

        return client.from("answers")
            .select {
                filter {
                    eq("id", answerId)
                }
            }
            .decodeSingle<AnswerDto>()
            .toDomain()
    }

    override suspend fun updateSessionScore(sessionId: String, score: Double) {
        client.from("sessions")
            .update({
                set("score", score)
            }) {
                filter {
                    eq("id", sessionId)
                }
            }
    }
}
