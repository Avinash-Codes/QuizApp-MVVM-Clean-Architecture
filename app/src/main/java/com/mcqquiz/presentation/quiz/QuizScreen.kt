package com.mcqquiz.presentation.quiz

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mcqquiz.core.AppError
import com.mcqquiz.presentation.quiz.components.OptionCard
import com.mcqquiz.presentation.quiz.components.StreakBadge
import com.mcqquiz.presentation.results.ResultsScreen
import com.mcqquiz.presentation.theme.StreakAmber

/**
 * Stateful entry point: collects state from the ViewModel and delegates to a
 * stateless content composable (easy to preview and test).
 */
@Composable
fun QuizRoute(
    onFinish: () -> Unit,
    viewModel: QuizViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    QuizScreen(
        uiState = uiState,
        onOptionSelected = viewModel::onOptionSelected,
        onSkip = viewModel::onSkip,
        onRetryLoad = viewModel::loadQuestions,
        onRestart = viewModel::restart,
        onFinish = onFinish,
    )
}

@Composable
fun QuizScreen(
    uiState: QuizUiState,
    onOptionSelected: (Int) -> Unit,
    onSkip: () -> Unit,
    onRetryLoad: () -> Unit,
    onRestart: () -> Unit,
    onFinish: () -> Unit,
) {
    // Intercept back button when the quiz is active so the user can't exit early
    BackHandler(enabled = uiState is QuizUiState.InProgress) {
        // Do nothing to block the back navigation.
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding(),
    ) {
        when (uiState) {
            is QuizUiState.Loading -> LoadingContent()
            is QuizUiState.LoadFailed -> ErrorContent(uiState.error, onRetryLoad)
            is QuizUiState.InProgress -> InProgressContent(uiState, onOptionSelected, onSkip)
            is QuizUiState.Finished -> ResultsScreen(
                summary = uiState.summary,
                onRestart = onRestart,
                onFinish = onFinish,
            )
        }
    }
}

@Composable
private fun LoadingContent() {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Preparing your quiz…",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun ErrorContent(error: AppError, onRetry: () -> Unit) {
    val message = when (error) {
        AppError.Network -> "You appear to be offline and no questions are cached yet. Check your connection and try again."
        AppError.EmptyData -> "No playable questions were found. Please try again later."
        is AppError.Unknown -> "Something went wrong while loading the quiz."
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "Couldn't load the quiz",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(onClick = onRetry) {
            Text("Retry")
        }
    }
}

@Composable
private fun InProgressContent(
    state: QuizUiState.InProgress,
    onOptionSelected: (Int) -> Unit,
    onSkip: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
            // Swipe left to skip the current question.
            .pointerInput(state.currentIndex, state.reveal) {
                var dragTotal = 0f
                detectHorizontalDragGestures(
                    onDragStart = { dragTotal = 0f },
                    onHorizontalDrag = { _, dragAmount -> dragTotal += dragAmount },
                    onDragEnd = {
                        if (dragTotal < -SWIPE_SKIP_THRESHOLD_PX && state.reveal == null) {
                            onSkip()
                        }
                    },
                )
            },
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        QuizHeader(state)
        Spacer(modifier = Modifier.height(20.dp))

        AnimatedContent(
            targetState = state.currentIndex,
            transitionSpec = {
                (slideInHorizontally(tween(320)) { it / 2 } + fadeIn(tween(320)))
                    .togetherWith(
                        slideOutHorizontally(tween(220)) { -it / 2 } + fadeOut(tween(220))
                    )
            },
            label = "questionTransition",
            modifier = Modifier.weight(1f),
        ) { index ->
            val question = state.questions[index]
            val reveal = if (index == state.currentIndex) state.reveal else null

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
            ) {
                Text(
                    text = question.text,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(modifier = Modifier.height(24.dp))
                question.options.forEachIndexed { optionIndex, option ->
                    OptionCard(
                        text = option,
                        index = optionIndex,
                        reveal = reveal,
                        onClick = { onOptionSelected(optionIndex) },
                    )
                    if (optionIndex != question.options.lastIndex) {
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }

        QuizFooter(state = state, onSkip = onSkip)
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun QuizHeader(state: QuizUiState.InProgress) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "Question ${state.currentIndex + 1} of ${state.totalQuestions}",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        StreakBadge(streak = state.currentStreak, isActive = state.isStreakActive)
    }
    Spacer(modifier = Modifier.height(12.dp))

    val progress by animateFloatAsState(
        targetValue = (state.currentIndex + 1) / state.totalQuestions.toFloat(),
        animationSpec = tween(400),
        label = "quizProgress",
    )
    LinearProgressIndicator(
        progress = { progress },
        modifier = Modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(CircleShape),
        color = MaterialTheme.colorScheme.primary,
        trackColor = MaterialTheme.colorScheme.surfaceVariant,
    )

    // Celebration line when the streak lights up — engaging, not blocking.
    AnimatedVisibility(
        visible = state.isStreakActive,
        enter = fadeIn(tween(300)) + scaleIn(initialScale = 0.9f),
        exit = fadeOut(tween(200)),
    ) {
        Text(
            text = "You're on fire! ${state.currentStreak} in a row",
            style = MaterialTheme.typography.labelMedium,
            color = StreakAmber,
            modifier = Modifier.padding(top = 10.dp),
        )
    }
}

@Composable
private fun QuizFooter(
    state: QuizUiState.InProgress,
    onSkip: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "Swipe left to skip",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        TextButton(
            onClick = onSkip,
            enabled = state.reveal == null,
            modifier = Modifier.widthIn(min = 88.dp),
        ) {
            Text(
                text = "Skip",
                style = MaterialTheme.typography.labelLarge,
                color = if (state.reveal == null) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
        }
    }
}

private const val SWIPE_SKIP_THRESHOLD_PX = 160f
