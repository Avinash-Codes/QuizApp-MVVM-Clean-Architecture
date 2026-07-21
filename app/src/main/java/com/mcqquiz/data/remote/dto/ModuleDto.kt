package com.mcqquiz.data.remote.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class ModuleDto(
    val id: String,
    val title: String,
    val description: String,
    @Json(name = "questions_url") val questionsUrl: String
)