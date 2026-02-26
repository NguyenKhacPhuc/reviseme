package com.reviseme.app.presentation.screens.results

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import com.reviseme.app.presentation.components.ReviseOutlinedButton
import com.reviseme.app.presentation.components.ScoreIndicator
import com.reviseme.app.presentation.screens.upload.UploadScreen

data class ResultsScreen(val sessionId: String) : Screen {

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val screenModel = rememberScreenModel { ResultsScreenModel(sessionId) }
        val state by screenModel.state.collectAsState()

        LaunchedEffect(Unit) {
            screenModel.loadResults()
        }

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Results") },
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
            } else if (state.error != null) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = state.error!!,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Summary header
                    item {
                        ReviseCard {
                            Column(
                                modifier = Modifier.padding(20.dp).fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = state.session?.title ?: "Session Results",
                                    style = MaterialTheme.typography.titleLarge
                                )

                                val displayScore = state.session?.score ?: state.overallScore
                                ScoreIndicator(score = displayScore.toInt())

                                Text(
                                    text = "Overall Score",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    // Category breakdown
                    if (state.categoryScores.isNotEmpty()) {
                        item {
                            Text(
                                text = "Score Breakdown",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        item {
                            ReviseCard {
                                Column(
                                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    state.categoryScores.forEach { categoryScore ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text(
                                                    text = categoryScore.category,
                                                    style = MaterialTheme.typography.bodyMedium
                                                )
                                                Text(
                                                    text = "${categoryScore.count} questions",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.outline
                                                )
                                            }
                                            ScoreIndicator(score = categoryScore.averageScore.toInt())
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Q&A pairs
                    if (state.pairs.isNotEmpty()) {
                        item {
                            Text(
                                text = "Questions & Answers",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }

                    items(state.pairs) { pair ->
                        ReviseCard {
                            Column(
                                modifier = Modifier.padding(16.dp).fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Q${pair.question.ordinal}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    pair.answer?.score?.let { score ->
                                        ScoreIndicator(score = score)
                                    }
                                }

                                Text(
                                    text = pair.question.content,
                                    style = MaterialTheme.typography.bodyLarge
                                )

                                pair.answer?.let { answer ->
                                    HorizontalDivider()

                                    Text(
                                        text = "Your Answer:",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.outline
                                    )
                                    Text(
                                        text = answer.content,
                                        style = MaterialTheme.typography.bodyMedium
                                    )

                                    answer.feedback?.let { feedback ->
                                        HorizontalDivider()
                                        Text(
                                            text = "Feedback:",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.outline
                                        )
                                        Text(
                                            text = feedback,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Action buttons
                    item {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ReviseButton(
                                text = "Done",
                                onClick = { navigator.popUntilRoot() },
                                modifier = Modifier.fillMaxWidth()
                            )
                            ReviseOutlinedButton(
                                text = "Retake",
                                onClick = { navigator.push(UploadScreen()) },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(16.dp))
                        }
                    }
                }
            }
        }
    }
}
