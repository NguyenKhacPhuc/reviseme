package com.reviseme.app.presentation.screens.practice

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.model.rememberScreenModel
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.reviseme.app.presentation.components.ReviseButton
import com.reviseme.app.presentation.components.ReviseCard
import com.reviseme.app.presentation.components.ScoreIndicator
import com.reviseme.app.presentation.screens.results.ResultsScreen

data class PracticeScreen(
    val sessionId: String,
    val questionIndex: Int = 0
) : Screen {

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val screenModel = rememberScreenModel {
            PracticeScreenModel(sessionId, questionIndex)
        }
        val state by screenModel.state.collectAsState()

        LaunchedEffect(Unit) {
            screenModel.loadQuestions()
        }

        // Navigate to results on completion
        LaunchedEffect(state.isComplete) {
            if (state.isComplete) {
                navigator.replace(ResultsScreen(sessionId))
            }
        }

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Practice") },
                    navigationIcon = {
                        IconButton(onClick = { navigator.pop() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                )
            }
        ) { padding ->
            if (state.isLoading) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Progress
                    if (state.totalQuestions > 0) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Question ${state.currentIndex + 1} of ${state.totalQuestions}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            LinearProgressIndicator(
                                progress = {
                                    (state.currentIndex + 1).toFloat() / state.totalQuestions.toFloat()
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    // Current question card
                    state.currentQuestion?.let { question ->
                        ReviseCard {
                            Column(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Q${question.ordinal}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    question.category?.let { cat ->
                                        Text(
                                            text = cat.replaceFirstChar { it.uppercase() },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.outline
                                        )
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = question.content,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            }
                        }
                    }

                    // Answer input
                    if (!state.hasSubmittedCurrent) {
                        OutlinedTextField(
                            value = state.currentAnswer,
                            onValueChange = { screenModel.onIntent(PracticeIntent.SetAnswer(it)) },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Your answer") },
                            minLines = 5,
                            maxLines = 10,
                            enabled = !state.isSubmitting
                        )

                        ReviseButton(
                            text = "Submit & Get Feedback",
                            onClick = { screenModel.onIntent(PracticeIntent.SubmitAnswer) },
                            modifier = Modifier.fillMaxWidth(),
                            isLoading = state.isSubmitting,
                            enabled = state.currentAnswer.isNotBlank()
                        )
                    }

                    // Feedback section
                    if (state.hasSubmittedCurrent) {
                        ReviseCard {
                            Column(
                                modifier = Modifier.padding(16.dp).fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Feedback",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    state.currentScore?.let { score ->
                                        ScoreIndicator(score = score)
                                    }
                                }
                                state.currentFeedback?.let { feedback ->
                                    Text(
                                        text = feedback,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        ReviseButton(
                            text = if (state.isLastQuestion) "See Results" else "Next Question",
                            onClick = { screenModel.onIntent(PracticeIntent.NextQuestion) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    // Error
                    state.error?.let { error ->
                        Text(
                            text = error,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }
    }
}
