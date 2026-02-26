package com.reviseme.app.presentation.screens.upload

import cafe.adriel.voyager.core.model.ScreenModel
import cafe.adriel.voyager.core.model.screenModelScope
import com.reviseme.app.di.AppModule
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class UploadUiState(
    val jdFileName: String? = null,
    val jdPastedText: String = "",
    val jdBytes: ByteArray? = null,
    val cvFileName: String? = null,
    val cvPastedText: String = "",
    val cvBytes: ByteArray? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val createdSessionId: String? = null
) {
    val hasJd: Boolean get() = jdBytes != null || jdPastedText.isNotBlank()
}

sealed interface UploadIntent {
    data class SetJdFile(val name: String, val bytes: ByteArray) : UploadIntent
    data class SetJdPastedText(val text: String) : UploadIntent
    data class SetCvFile(val name: String, val bytes: ByteArray) : UploadIntent
    data class SetCvPastedText(val text: String) : UploadIntent
    object ClearJd : UploadIntent
    object ClearCv : UploadIntent
    object Submit : UploadIntent
    object ClearError : UploadIntent
}

class UploadScreenModel : ScreenModel {

    private val documentRepo = AppModule.documentRepository
    private val sessionRepo = AppModule.sessionRepository

    private val _state = MutableStateFlow(UploadUiState())
    val state: StateFlow<UploadUiState> = _state.asStateFlow()

    fun onIntent(intent: UploadIntent) {
        when (intent) {
            is UploadIntent.SetJdFile -> _state.update {
                it.copy(jdFileName = intent.name, jdBytes = intent.bytes, jdPastedText = "", error = null)
            }
            is UploadIntent.SetJdPastedText -> _state.update {
                it.copy(jdPastedText = intent.text, error = null)
            }
            is UploadIntent.SetCvFile -> _state.update {
                it.copy(cvFileName = intent.name, cvBytes = intent.bytes, cvPastedText = "", error = null)
            }
            is UploadIntent.SetCvPastedText -> _state.update {
                it.copy(cvPastedText = intent.text, error = null)
            }
            is UploadIntent.ClearJd -> _state.update {
                it.copy(jdFileName = null, jdBytes = null, jdPastedText = "")
            }
            is UploadIntent.ClearCv -> _state.update {
                it.copy(cvFileName = null, cvBytes = null, cvPastedText = "")
            }
            is UploadIntent.ClearError -> _state.update { it.copy(error = null) }
            is UploadIntent.Submit -> submit()
        }
    }

    private fun submit() {
        val current = _state.value
        if (!current.hasJd) {
            _state.update { it.copy(error = "Job description is required") }
            return
        }

        _state.update { it.copy(isLoading = true, error = null) }
        screenModelScope.launch {
            try {
                // 1. Upload JD
                val jdBytes = current.jdBytes ?: current.jdPastedText.encodeToByteArray()
                val jdFilename = current.jdFileName ?: "job_description.txt"
                val jdDoc = documentRepo.uploadDocument("jd", jdFilename, jdBytes)

                // 2. Parse JD
                documentRepo.parseDocument(jdDoc.id)

                // 3. Upload CV if provided
                var cvId: String? = null
                val hasCv = current.cvBytes != null || current.cvPastedText.isNotBlank()
                if (hasCv) {
                    val cvBytes = current.cvBytes ?: current.cvPastedText.encodeToByteArray()
                    val cvFilename = current.cvFileName ?: "resume.txt"
                    val cvDoc = documentRepo.uploadDocument("cv", cvFilename, cvBytes)
                    // 4. Parse CV
                    documentRepo.parseDocument(cvDoc.id)
                    cvId = cvDoc.id
                }

                // 5. Create session
                val session = sessionRepo.createSession(jdDoc.id, cvId)

                // 6. Generate questions
                sessionRepo.generateQuestions(session.id)

                _state.update { it.copy(isLoading = false, createdSessionId = session.id) }
            } catch (e: Exception) {
                _state.update { it.copy(isLoading = false, error = e.message ?: "Failed to create session") }
            }
        }
    }
}
