package com.mcqquiz.presentation.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val QuizColorScheme = darkColorScheme(
    primary = Teal,
    onPrimary = Ink,
    primaryContainer = TealDark,
    onPrimaryContainer = Ink,
    secondary = StreakAmber,
    onSecondary = Ink,
    background = Ink,
    onBackground = Snow,
    surface = Slate,
    onSurface = Snow,
    surfaceVariant = SlateLight,
    onSurfaceVariant = Mist,
    error = WrongRed,
    onError = Ink,
    outline = SlateLight,
)

@Composable
fun McqQuizTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = QuizColorScheme,
        typography = QuizTypography,
        content = content,
    )
}
