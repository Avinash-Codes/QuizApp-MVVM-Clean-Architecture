package com.mcqquiz.core

/**
 * A lightweight result wrapper used across layer boundaries.
 *
 * Modelled as a sealed interface so consumers must exhaustively handle every
 * outcome — no silent failure paths.
 */
sealed interface Resource<out T> {
    data class Success<T>(val data: T) : Resource<T>
    data class Error(val error: AppError) : Resource<Nothing>
}

/**
 * Typed domain errors. The UI maps these to user-facing messages, keeping
 * error copy out of the data layer.
 */
sealed interface AppError {
    data object Network : AppError
    data object EmptyData : AppError
    data class Unknown(val message: String?) : AppError
}
