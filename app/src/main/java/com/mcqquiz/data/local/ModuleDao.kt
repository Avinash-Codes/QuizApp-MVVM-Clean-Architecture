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

    // Inserts a list of modules fetched from the API.
    // REPLACE ensures if the API changes a title, our local DB updates automatically.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(modules: List<ModuleEntity>)

    // Updates a specific module's status and score when the user finishes a quiz
    @Query("UPDATE modules SET status = :status, score = :score WHERE id = :moduleId")
    suspend fun updateModuleProgress(moduleId: String, status: String, score: Int)

}