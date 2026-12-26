package com.autofueltracker.domain

/**
 * Represents the result of a network/repository operation with offline-first support.
 */
sealed class NetworkResult<out T> {
    data object Loading : NetworkResult<Nothing>()
    data class Success<T>(val data: T, val fromCache: Boolean = false) : NetworkResult<T>()
    data class Error<T>(val message: String, val cachedData: T? = null) : NetworkResult<T>()
}
