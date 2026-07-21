package com.mcqquiz.data.remote

import com.mcqquiz.data.remote.dto.ModuleDto
import com.mcqquiz.data.remote.dto.QuestionDto
import retrofit2.http.GET
import retrofit2.http.Url

/**
 * Retrofit service for the quiz questions endpoint.
 */
interface QuizApi {

    // 1. New endpoint to fetch the list of available modules
    @GET(MODULES_PATH)
    suspend fun getModules(): List<ModuleDto>
    // 2. Updated endpoint to fetch questions using a dynamic URL.
    // The @Url annotation tells Retrofit to ignore the base URL and use this exact URL instead.
    @GET
    suspend fun getQuestionsForModule(@Url url: String): List<QuestionDto>

    companion object {
        const val MODULES_PATH = "dr-samrat/ee986f16da9d8303c1acfd364ece22c5/raw"
    }
}
