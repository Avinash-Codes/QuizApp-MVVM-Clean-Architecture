package com.mcqquiz.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.mcqquiz.data.local.entity.ModuleEntity
import com.mcqquiz.data.local.entity.QuestionEntity

@Database(
    entities = [QuestionEntity::class, ModuleEntity::class],
    version = 2,
    exportSchema = false,
)
@TypeConverters(OptionsConverter::class)
abstract class QuizDatabase : RoomDatabase() {

    abstract fun questionDao(): QuestionDao

    abstract fun moduleDao(): ModuleDao

    companion object {
        const val NAME = "quiz.db"
    }
}
