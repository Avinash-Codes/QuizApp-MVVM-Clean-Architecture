package com.mcqquiz.data.remote.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

/**
 * Network DTO matching the gist JSON shape.
 *
 * `generateAdapter = true` makes Moshi generate a compile-time adapter via
 * KSP — no runtime reflection (unlike Gson), which is faster and R8-safe.
 */
@JsonClass(generateAdapter = true)
data class QuestionDto(
    @Json(name = "id") val id: Int,
    @Json(name = "question") val question: String,
    @Json(name = "options") val options: List<String>,
    @Json(name = "correctOptionIndex") val correctOptionIndex: Int = -1,
)
