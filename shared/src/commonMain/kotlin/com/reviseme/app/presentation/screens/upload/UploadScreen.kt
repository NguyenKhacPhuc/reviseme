package com.reviseme.app.presentation.screens.upload

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.model.rememberScreenModel
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.reviseme.app.presentation.components.DocumentUploadCard
import com.reviseme.app.presentation.components.LoadingState
import com.reviseme.app.presentation.components.ReviseButton
import com.reviseme.app.presentation.screens.questions.QuestionsScreen
import io.github.vinceglb.filekit.compose.rememberFilePickerLauncher
import io.github.vinceglb.filekit.core.PickerType

class UploadScreen : Screen {

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val screenModel = rememberScreenModel { UploadScreenModel() }
        val state by screenModel.state.collectAsState()
        val snackbarHostState = remember { SnackbarHostState() }

        // Navigate on success
        LaunchedEffect(state.createdSessionId) {
            state.createdSessionId?.let { sessionId ->
                navigator.replace(QuestionsScreen(sessionId))
            }
        }

        // Show errors
        LaunchedEffect(state.error) {
            state.error?.let {
                snackbarHostState.showSnackbar(it)
                screenModel.onIntent(UploadIntent.ClearError)
            }
        }

        val scope = rememberCoroutineScope()

        // File pickers
        val jdPicker = rememberFilePickerLauncher(
            type = PickerType.File(extensions = listOf("pdf", "txt"))
        ) { file ->
            file?.let { platformFile ->
                scope.launch {
                    screenModel.onIntent(
                        UploadIntent.SetJdFile(
                            name = platformFile.name,
                            bytes = platformFile.readBytes()
                        )
                    )
                }
            }
        }

        val cvPicker = rememberFilePickerLauncher(
            type = PickerType.File(extensions = listOf("pdf", "txt"))
        ) { file ->
            file?.let { platformFile ->
                scope.launch {
                    screenModel.onIntent(
                        UploadIntent.SetCvFile(
                            name = platformFile.name,
                            bytes = platformFile.readBytes()
                        )
                    )
                }
            }
        }

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("New Session") },
                    navigationIcon = {
                        IconButton(onClick = { navigator.pop() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                )
            },
            snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { padding ->
            if (state.isLoading) {
                LoadingState(modifier = Modifier.padding(padding))
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Upload your documents to generate tailored interview questions.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    DocumentUploadCard(
                        label = "Job Description",
                        isRequired = true,
                        selectedFileName = state.jdFileName,
                        pastedText = state.jdPastedText,
                        onPickFile = { jdPicker.launch() },
                        onPasteTextChange = { screenModel.onIntent(UploadIntent.SetJdPastedText(it)) },
                        onClear = { screenModel.onIntent(UploadIntent.ClearJd) }
                    )

                    DocumentUploadCard(
                        label = "CV / Resume",
                        isRequired = false,
                        selectedFileName = state.cvFileName,
                        pastedText = state.cvPastedText,
                        onPickFile = { cvPicker.launch() },
                        onPasteTextChange = { screenModel.onIntent(UploadIntent.SetCvPastedText(it)) },
                        onClear = { screenModel.onIntent(UploadIntent.ClearCv) }
                    )

                    ReviseButton(
                        text = "Generate Questions",
                        onClick = { screenModel.onIntent(UploadIntent.Submit) },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = state.hasJd
                    )
                }
            }
        }
    }
}
