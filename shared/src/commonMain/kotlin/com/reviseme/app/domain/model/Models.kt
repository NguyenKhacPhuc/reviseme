package com.reviseme.app.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Document(
    val id: String = "",
    val type: String, // "jd" or "cv"
    val filename: String,
    val storagePath: String = "",
    val extractedText: String? = null,
    val createdAt: String = ""
)

@Serializable
data class Session(
    val id: String = "",
    val jdId: String,
    val cvId: String? = null,
    val title: String? = null,
    val status: String = "pending", // pending, generating, ready, in_progress, completed
    val score: Double? = null,
    val createdAt: String = ""
)

@Serializable
data class Question(
    val id: String = "",
    val sessionId: String = "",
    val ordinal: Int,
    val content: String,
    val category: String? = null, // technical, behavioral, situational
    val createdAt: String = ""
)

@Serializable
data class Answer(
    val id: String = "",
    val questionId: String,
    val content: String,
    val feedback: String? = null,
    val score: Int? = null,
    val createdAt: String = ""
)
