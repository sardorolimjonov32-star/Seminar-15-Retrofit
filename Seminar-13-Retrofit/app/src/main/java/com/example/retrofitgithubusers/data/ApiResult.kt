package com.example.retrofitgithubusers.data

import retrofit2.HttpException
import java.io.IOException

sealed interface ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>
    data class NetworkError(val message: String) : ApiResult<Nothing>
    data class HttpError(val code: Int, val message: String) : ApiResult<Nothing>
    data class UnknownError(val message: String) : ApiResult<Nothing>
}

suspend fun <T> safeApiCall(block: suspend () -> T): ApiResult<T> {
    return try {
        ApiResult.Success(block())
    } catch (error: IOException) {
        ApiResult.NetworkError(error.message ?: "No network")
    } catch (error: HttpException) {
        ApiResult.HttpError(error.code(), error.message())
    } catch (error: Exception) {
        ApiResult.UnknownError(error.message ?: "Something went wrong")
    }
}
