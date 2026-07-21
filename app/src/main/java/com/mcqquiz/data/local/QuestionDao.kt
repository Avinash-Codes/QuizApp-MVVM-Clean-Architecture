package com.mcqquiz.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.mcqquiz.data.local.entity.QuestionEntity

@Dao
interface QuestionDao {
    // UPDATE: We now only want questions for a specific module
    @Query("SELECT * FROM questions WHERE moduleId = :moduleId ORDER BY id ASC")
    suspend fun getQuestionsForModule(moduleId: String): List<QuestionEntity>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(questions: List<QuestionEntity>)
    // UPDATE: We only clear questions for a specific module before inserting new ones
    @Query("DELETE FROM questions WHERE moduleId = :moduleId")
    suspend fun clearModuleQuestions(moduleId: String)
    /**
     * Atomically replaces the cached questions for a specific module.
     */
    @Transaction
    suspend fun replaceModuleQuestions(moduleId: String, questions: List<QuestionEntity>) {
        clearModuleQuestions(moduleId)
        insertAll(questions)
    }
}
