package com.mcqquiz.data.remote

import com.mcqquiz.data.remote.dto.QuestionDto
import retrofit2.http.GET

/**
 * Retrofit service for the quiz questions endpoint.
 */
interface QuizApi {

    @GET(QUESTIONS_PATH)
    suspend fun getQuestions(): List<QuestionDto>

    companion object {
        const val QUESTIONS_PATH =
            "dr-samrat/53846277a8fcb034e482906ccc0d12b2/raw"
    }
}
