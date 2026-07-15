package com.mcqquiz.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.mcqquiz.data.local.entity.QuestionEntity

@Dao
interface QuestionDao {

    @Query("SELECT * FROM questions ORDER BY id ASC")
    suspend fun getAll(): List<QuestionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(questions: List<QuestionEntity>)

    @Query("DELETE FROM questions")
    suspend fun clear()

    /**
     * Atomically replaces the cached question set so a partial write can
     * never leave the cache in a mixed old/new state.
     */
    @Transaction
    suspend fun replaceAll(questions: List<QuestionEntity>) {
        clear()
        insertAll(questions)
    }
}
