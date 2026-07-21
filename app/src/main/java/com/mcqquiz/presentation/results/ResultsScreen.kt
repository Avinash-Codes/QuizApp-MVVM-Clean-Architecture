package com.mcqquiz.presentation.results

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mcqquiz.presentation.quiz.AnswerOutcome
import com.mcqquiz.presentation.quiz.AnswerRecord
import com.mcqquiz.presentation.quiz.QuizSummary
import com.mcqquiz.presentation.theme.CorrectGreen
import com.mcqquiz.presentation.theme.StreakAmber
import com.mcqquiz.presentation.theme.WrongRed

/**
 * Results screen: animated score ring, stat chips (correct / wrong / skipped /
 * longest streak), a per-question review list, and a restart action.
 */
@Composable
fun ResultsScreen(
    summary: QuizSummary,
    onRestart: () -> Unit,
    onFinish: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(modifier = Modifier.height(28.dp))
        Text(
            text = headlineFor(summary),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(24.dp))

        ScoreRing(correct = summary.correct, total = summary.total)
        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            StatChip("Correct", summary.correct.toString(), CorrectGreen, Modifier.weight(1f))
            StatChip("Wrong", summary.wrong.toString(), WrongRed, Modifier.weight(1f))
            StatChip("Skipped", summary.skipped.toString(), MaterialTheme.colorScheme.onSurfaceVariant, Modifier.weight(1f))
        }
        Spacer(modifier = Modifier.height(10.dp))
        LongestStreakCard(longestStreak = summary.longestStreak)
        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Review",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(10.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(summary.records, key = { it.question.id }) { record ->
                ReviewRow(record)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = onRestart,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(16.dp),
        ) {
            Text(text = "Restart Quiz", style = MaterialTheme.typography.labelLarge)
        }
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedButton(
            onClick = onFinish,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(16.dp),
        ) {
            Text(text = "Back to Modules", style = MaterialTheme.typography.labelLarge)
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

private fun headlineFor(summary: QuizSummary): String {
    val ratio = if (summary.total == 0) 0f else summary.correct / summary.total.toFloat()
    return when {
        ratio >= 0.8f -> "Outstanding!"
        ratio >= 0.5f -> "Nice work!"
        else -> "Keep practicing!"
    }
}

@Composable
private fun ScoreRing(correct: Int, total: Int) {
    val target = if (total == 0) 0f else correct / total.toFloat()

    // Animate from 0 on first composition for a satisfying reveal.
    var started by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { started = true }
    val progress by animateFloatAsState(
        targetValue = if (started) target else 0f,
        animationSpec = tween(durationMillis = 900),
        label = "scoreRing",
    )

    Box(contentAlignment = Alignment.Center) {
        CircularProgressIndicator(
            progress = { progress },
            modifier = Modifier.size(150.dp),
            strokeWidth = 10.dp,
            strokeCap = StrokeCap.Round,
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$correct/$total",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = "correct",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun StatChip(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = accent,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun LongestStreakCard(longestStreak: Int) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = StreakAmber.copy(alpha = 0.10f),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Filled.LocalFireDepartment,
                contentDescription = null,
                tint = StreakAmber,
                modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "Longest streak",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = "$longestStreak in a row",
                style = MaterialTheme.typography.titleMedium,
                color = StreakAmber,
            )
        }
    }
}

@Composable
private fun ReviewRow(record: AnswerRecord) {
    val (icon, tint, detail) = when (record.outcome) {
        AnswerOutcome.CORRECT -> Triple(
            Icons.Filled.CheckCircle,
            CorrectGreen,
            record.question.options[record.question.correctOptionIndex],
        )
        AnswerOutcome.WRONG -> Triple(
            Icons.Filled.Cancel,
            WrongRed,
            "Correct: ${record.question.options[record.question.correctOptionIndex]}",
        )
        AnswerOutcome.SKIPPED -> Triple(
            Icons.Filled.SkipNext,
            MaterialTheme.colorScheme.onSurfaceVariant,
            "Skipped — answer: ${record.question.options[record.question.correctOptionIndex]}",
        )
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ReviewIcon(icon = icon, tint = tint, outcome = record.outcome)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = record.question.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = detail,
                    style = MaterialTheme.typography.labelMedium,
                    color = tint,
                )
            }
        }
    }
}

@Composable
private fun ReviewIcon(icon: ImageVector, tint: Color, outcome: AnswerOutcome) {
    val description = when (outcome) {
        AnswerOutcome.CORRECT -> "Answered correctly"
        AnswerOutcome.WRONG -> "Answered incorrectly"
        AnswerOutcome.SKIPPED -> "Skipped"
    }
    Icon(
        imageVector = icon,
        contentDescription = description,
        tint = tint,
        modifier = Modifier.size(22.dp),
    )
}
