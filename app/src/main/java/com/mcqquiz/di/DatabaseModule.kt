package com.mcqquiz.di

import android.content.Context
import androidx.room.Room
import com.mcqquiz.data.local.ModuleDao // <-- Make sure to add this import
import com.mcqquiz.data.local.QuestionDao
import com.mcqquiz.data.local.QuizDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): QuizDatabase =
        Room.databaseBuilder(context, QuizDatabase::class.java, QuizDatabase.NAME)
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    fun provideQuestionDao(db: QuizDatabase): QuestionDao = db.questionDao()

    // Add this new provider for ModuleDao
    @Provides
    fun provideModuleDao(db: QuizDatabase): ModuleDao = db.moduleDao()
}
