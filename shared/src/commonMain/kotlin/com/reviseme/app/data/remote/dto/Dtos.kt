package com.reviseme.app.data.remote.dto

import com.reviseme.app.domain.model.Answer
import com.reviseme.app.domain.model.Document
import com.reviseme.app.domain.model.Question
import com.reviseme.app.domain.model.Session
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DocumentDto(
    val id: String = "",
    val type: String,
    val filename: String,
    @SerialName("storage_path")
    val storagePath: String = "",
    @SerialName("extracted_text")
    val extractedText: String? = null,
    @SerialName("created_at")
    val createdAt: String = "",
    @SerialName("user_id")
    val userId: String = ""
)

fun DocumentDto.toDomain(): Document = Document(
    id = id,
    type = type,
    filename = filename,
    storagePath = storagePath,
    extractedText = extractedText,
    createdAt = createdAt
)

fun Document.toDto(userId: String): DocumentDto = DocumentDto(
    id = id,
    type = type,
    filename = filename,
    storagePath = storagePath,
    extractedText = extractedText,
    createdAt = createdAt,
    userId = userId
)

@Serializable
data class SessionDto(
    val id: String = "",
    @SerialName("jd_id")
    val jdId: String,
    @SerialName("cv_id")
    val cvId: String? = null,
    val title: String? = null,
    val status: String = "pending",
    val score: Double? = null,
    @SerialName("created_at")
    val createdAt: String = "",
    @SerialName("user_id")
    val userId: String = ""
)

fun SessionDto.toDomain(): Session = Session(
    id = id,
    jdId = jdId,
    cvId = cvId,
    title = title,
    status = status,
    score = score,
    createdAt = createdAt
)

fun Session.toDto(userId: String): SessionDto = SessionDto(
    id = id,
    jdId = jdId,
    cvId = cvId,
    title = title,
    status = status,
    score = score,
    createdAt = createdAt,
    userId = userId
)

@Serializable
data class QuestionDto(
    val id: String = "",
    @SerialName("session_id")
    val sessionId: String = "",
    val ordinal: Int,
    val content: String,
    val category: String? = null,
    @SerialName("created_at")
    val createdAt: String = ""
)

fun QuestionDto.toDomain(): Question = Question(
    id = id,
    sessionId = sessionId,
    ordinal = ordinal,
    content = content,
    category = category,
    createdAt = createdAt
)

@Serializable
data class AnswerDto(
    val id: String = "",
    @SerialName("question_id")
    val questionId: String,
    val content: String,
    val feedback: String? = null,
    val score: Int? = null,
    @SerialName("created_at")
    val createdAt: String = ""
)

fun AnswerDto.toDomain(): Answer = Answer(
    id = id,
    questionId = questionId,
    content = content,
    feedback = feedback,
    score = score,
    createdAt = createdAt
)

fun Answer.toDto(): AnswerDto = AnswerDto(
    id = id,
    questionId = questionId,
    content = content,
    feedback = feedback,
    score = score,
    createdAt = createdAt
)
