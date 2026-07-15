package com.mcqquiz.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity used as the offline cache of questions.
 *
 * Options are stored as a single delimited string via [OptionsConverter] to
 * keep the schema simple for this bounded data set.
 */
@Entity(tableName = "questions")
data class QuestionEntity(
    @PrimaryKey val id: Int,
    val text: String,
    val options: List<String>,
    val correctOptionIndex: Int,
)
