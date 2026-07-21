package com.mcqquiz.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.mcqquiz.presentation.modules.ModuleListRoute
import com.mcqquiz.presentation.quiz.QuizRoute
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

/** Type-safe route constants and builders. */
object Routes {
    const val MODULE_LIST = "module_list"

    // The base route definition for the NavGraph
    const val QUIZ_BASE = "quiz/{moduleId}/{questionsUrl}"

    // Argument Keys
    const val ARG_MODULE_ID = "moduleId"
    const val ARG_QUESTIONS_URL = "questionsUrl"

    // Helper to safely build the navigation route with arguments
    fun createQuizRoute(moduleId: String, questionsUrl: String): String {
        val encodedUrl = URLEncoder.encode(questionsUrl, StandardCharsets.UTF_8.toString())
        return "quiz/$moduleId/$encodedUrl"
    }
}

/**
 * Single-activity navigation graph.
 *
 * Quiz and Results are rendered within the same destination so the
 * QuizViewModel is naturally shared without cross-destination lookups.
 */
@Composable
fun QuizNavHost(
    navController: NavHostController = rememberNavController(),
) {
    NavHost(
        navController = navController,
        startDestination = Routes.MODULE_LIST,
    ) {

        // 1. The Module List Screen
        composable(Routes.MODULE_LIST) {
            ModuleListRoute(
                onNavigateToQuiz = { moduleId, questionsUrl ->
                    navController.navigate(Routes.createQuizRoute(moduleId, questionsUrl))
                }
            )
        }

        // 2. The Quiz + Results Screen (ViewModel scoped to this destination)
        composable(
            route = Routes.QUIZ_BASE,
            arguments = listOf(
                navArgument(Routes.ARG_MODULE_ID) { type = NavType.StringType },
                navArgument(Routes.ARG_QUESTIONS_URL) { type = NavType.StringType }
            )
        ) {
            QuizRoute(
                onFinish = {
                    navController.popBackStack(Routes.MODULE_LIST, inclusive = false)
                }
            )
        }
    }
}
