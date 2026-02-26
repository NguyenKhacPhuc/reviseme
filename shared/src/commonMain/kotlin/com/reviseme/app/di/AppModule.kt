package com.reviseme.app.di

import com.reviseme.app.data.repository.AuthRepositoryImpl
import com.reviseme.app.data.repository.DocumentRepositoryImpl
import com.reviseme.app.data.repository.SessionRepositoryImpl
import com.reviseme.app.domain.repository.AuthRepository
import com.reviseme.app.domain.repository.DocumentRepository
import com.reviseme.app.domain.repository.SessionRepository

object AppModule {

    val authRepository: AuthRepository by lazy {
        AuthRepositoryImpl()
    }

    val documentRepository: DocumentRepository by lazy {
        DocumentRepositoryImpl()
    }

    val sessionRepository: SessionRepository by lazy {
        SessionRepositoryImpl()
    }
}
