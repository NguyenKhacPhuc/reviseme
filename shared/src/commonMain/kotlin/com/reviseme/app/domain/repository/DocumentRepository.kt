package com.reviseme.app.domain.repository

import com.reviseme.app.domain.model.Document

interface DocumentRepository {
    suspend fun uploadDocument(type: String, filename: String, fileBytes: ByteArray): Document
    suspend fun getDocuments(): List<Document>
    suspend fun parseDocument(documentId: String)
}
