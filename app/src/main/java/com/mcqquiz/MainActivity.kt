package com.mcqquiz

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.mcqquiz.presentation.navigation.QuizNavHost
import com.mcqquiz.presentation.theme.McqQuizTheme
import dagger.hilt.android.AndroidEntryPoint

/**
 * Single-activity app. The AndroidX splash screen covers process start, then
 * the Compose UI takes over with an in-app loading state while questions are
 * fetched (network) or restored (Room cache).
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            McqQuizTheme {
                QuizNavHost()
            }
        }
    }
}
