package com.mcqquiz.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.mcqquiz.presentation.quiz.QuizRoute
import com.mcqquiz.presentation.quiz.QuizUiState
import com.mcqquiz.presentation.quiz.QuizViewModel
import com.mcqquiz.presentation.results.ResultsScreen

/** Type-safe route constants. */
object Routes {
    const val QUIZ = "quiz"
    const val RESULTS = "results"
}

/**
 * Single-activity navigation graph.
 *
 * The [QuizViewModel] is scoped to the quiz back-stack entry and shared with
 * the results screen, so the session summary flows between destinations
 * without serializing state through navigation arguments.
 */
@Composable
fun QuizNavHost(
    navController: NavHostController = rememberNavController(),
) {
    NavHost(
        navController = navController,
        startDestination = Routes.QUIZ,
    ) {
        composable(Routes.QUIZ) {
            QuizRoute(
                onQuizFinished = {
                    navController.navigate(Routes.RESULTS) {
                        launchSingleTop = true
                    }
                },
            )
        }

        composable(Routes.RESULTS) { backStackEntry ->
            // Share the ViewModel owned by the quiz destination.
            val quizEntry = remember(backStackEntry) {
                navController.getBackStackEntry(Routes.QUIZ)
            }
            val viewModel: QuizViewModel = hiltViewModel(quizEntry)
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            val summary = (uiState as? QuizUiState.Finished)?.summary
            if (summary != null) {
                ResultsScreen(
                    summary = summary,
                    onRestart = {
                        viewModel.restart()
                        navController.popBackStack(Routes.QUIZ, inclusive = false)
                    },
                )
            }
        }
    }
}
