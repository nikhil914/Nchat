package com.example.nchat.presentation.common

/**
 * Sealed class representing UI state for all screens.
 * Used by ViewModels to communicate loading, success, and error states to the UI layer.
 */
sealed class UiState<out T> {
    data object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    data class Error(
        val message: String,
        val throwable: Throwable? = null
    ) : UiState<Nothing>()
}
