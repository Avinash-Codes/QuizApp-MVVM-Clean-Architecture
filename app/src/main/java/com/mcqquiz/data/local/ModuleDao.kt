package com.mcqquiz.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.mcqquiz.data.local.entity.ModuleEntity

@Dao
interface ModuleDao {

    // Retrieves all modules to display on the Start Screen
    @Query("SELECT * FROM modules")
    suspend fun getAllModules(): List<ModuleEntity>

    // IGNORE: If a module already exists, keep the user's saved progress intact.
    // New modules from the API are still inserted normally.
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(modules: List<ModuleEntity>)

    // Updates a specific module's status, score, AND totalQuestions when the user finishes a quiz
    @Query("UPDATE modules SET status = :status, score = :score, totalQuestions = :totalQuestions WHERE id = :moduleId")
    suspend fun updateModuleProgress(moduleId: String, status: String, score: Int, totalQuestions: Int)

    // Updates ONLY the totalQuestions count (called when questions are first fetched, before quiz completion)
    @Query("UPDATE modules SET totalQuestions = :count WHERE id = :moduleId")
    suspend fun updateTotalQuestions(moduleId: String, count: Int)
}