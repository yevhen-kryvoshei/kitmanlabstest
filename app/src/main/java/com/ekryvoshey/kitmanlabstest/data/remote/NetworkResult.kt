package com.ekryvoshey.kitmanlabstest.data.remote

sealed class NetworkResult<out T> {
    data class Success<out T>(val data: T?) : NetworkResult<T>()
    data class Error(val message: String? = null, val code: Int? = -1) : NetworkResult<Nothing>()
    object Loading : NetworkResult<Nothing>()
}
