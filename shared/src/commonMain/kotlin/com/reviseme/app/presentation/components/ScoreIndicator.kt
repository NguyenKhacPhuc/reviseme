package com.reviseme.app.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.reviseme.app.presentation.theme.ScoreHigh
import com.reviseme.app.presentation.theme.ScoreLow
import com.reviseme.app.presentation.theme.ScoreMedium

@Composable
fun ScoreIndicator(
    score: Int,
    modifier: Modifier = Modifier
) {
    val color = when {
        score >= 8 -> ScoreHigh
        score >= 4 -> ScoreMedium
        else -> ScoreLow
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        CircularProgressIndicator(
            progress = { score / 10f },
            modifier = Modifier.size(48.dp),
            color = color,
            trackColor = color.copy(alpha = 0.2f),
            strokeWidth = 4.dp,
        )
        Text(
            text = "$score/10",
            style = MaterialTheme.typography.labelMedium,
            color = color
        )
    }
}
