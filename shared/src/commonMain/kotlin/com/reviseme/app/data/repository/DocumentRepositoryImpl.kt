package com.reviseme.app.data.repository

import com.reviseme.app.data.remote.SupabaseClient
import com.reviseme.app.data.remote.dto.DocumentDto
import com.reviseme.app.data.remote.dto.toDomain
import com.reviseme.app.domain.model.Document
import com.reviseme.app.domain.repository.DocumentRepository
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.functions.functions
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.storage.storage
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class DocumentRepositoryImpl : DocumentRepository {

    private val client = SupabaseClient.client

    override suspend fun uploadDocument(
        type: String,
        filename: String,
        fileBytes: ByteArray
    ): Document {
        val userId = client.auth.currentUserOrNull()?.id
            ?: throw IllegalStateException("User not authenticated")

        val extension = filename.substringAfterLast(".", "pdf")
        val storagePath = "$userId/${generateUuid()}.$extension"

        // Upload to Storage bucket "uploads"
        client.storage.from("uploads").upload(
            path = storagePath,
            data = fileBytes
        )

        // Insert row into documents table
        val dto = DocumentDto(
            type = type,
            filename = filename,
            storagePath = storagePath,
            userId = userId
        )

        val inserted = client.from("documents")
            .insert(dto) {
                select()
            }
            .decodeSingle<DocumentDto>()

        return inserted.toDomain()
    }

    override suspend fun getDocuments(): List<Document> {
        return client.from("documents")
            .select {
                order("created_at", io.github.jan.supabase.postgrest.query.Order.DESCENDING)
            }
            .decodeList<DocumentDto>()
            .map { it.toDomain() }
    }

    override suspend fun parseDocument(documentId: String) {
        val body = buildJsonObject {
            put("document_id", documentId)
        }
        client.functions.invoke("parse-document", body)
    }

    private fun generateUuid(): String {
        // Simple UUID generation using random chars
        val chars = "abcdef0123456789"
        fun block(n: Int) = (1..n).map { chars.random() }.joinToString("")
        return "${block(8)}-${block(4)}-${block(4)}-${block(4)}-${block(12)}"
    }
}
