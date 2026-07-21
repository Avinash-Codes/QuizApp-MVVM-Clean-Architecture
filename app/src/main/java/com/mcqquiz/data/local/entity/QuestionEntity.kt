package com.mcqquiz.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Room entity used as the offline cache of questions.
 * Linked to Module via the moduleId foreign key.
 */
@Entity(
    tableName = "questions",
    foreignKeys = [
        ForeignKey(
            entity = ModuleEntity::class,
            parentColumns = ["id"],
            childColumns = ["moduleId"],
            onDelete = ForeignKey.CASCADE //if moduless is deleted, delete its questions too
        )
    ],
    indices = [
        Index("moduleId")
    ]
)

data class QuestionEntity(
    @PrimaryKey(autoGenerate = true)val localId: Int =0,//auto generate primary key
    val id : Int,// From JSONAPI
    val moduleId: String,
    val text: String,
    val options: List<String>,
    val correctOptionIndex: Int,
)
