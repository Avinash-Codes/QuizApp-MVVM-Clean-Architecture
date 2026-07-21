package com.mcqquiz.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Represnts a quiz module (eg. Android Basics,Kotlin etc)
 * Tracks users progress and score for specific module
 */

@Entity(tableName = "modules")
data class ModuleEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val status: String,
    val score: Int,
    val totalQuestions: Int,
    val questionsUrl: String
)

