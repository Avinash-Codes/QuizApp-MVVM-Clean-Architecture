package com.mcqquiz.di

import com.mcqquiz.data.repository.QuestionRepositoryImpl
import com.mcqquiz.domain.repository.QuestionRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Binds the data-layer implementation to the domain-layer contract.
 * `@Binds` keeps this zero-cost — no factory method body is generated.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindQuestionRepository(
        impl: QuestionRepositoryImpl,
    ): QuestionRepository
}
