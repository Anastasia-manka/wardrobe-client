package com.example.wardrobe_client.data.remote.error

import com.example.wardrobe_client.domain.model.AppError
import retrofit2.HttpException
import java.io.IOException
import java.net.ConnectException
import java.net.NoRouteToHostException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import kotlin.coroutines.cancellation.CancellationException

fun Throwable.toAppError(): AppError = when (this) {
    is AppError -> this
    is UnknownHostException, is NoRouteToHostException -> AppError.NoInternet
    is SocketTimeoutException, is ConnectException -> AppError.ServerUnavailable
    is HttpException -> when (code()) {
        400 -> AppError.BadRequest
        401, 403 -> AppError.SessionExpired
        404 -> AppError.NotFound
        409 -> AppError.Conflict
        in 500..599 -> AppError.Server
        else -> AppError.Unknown
    }
    is IOException -> AppError.NoInternet
    else -> AppError.Unknown
}

inline fun <T> safeCall(block: () -> T): Result<T> = try {
    Result.success(block())
} catch (e: CancellationException) {
    throw e
} catch (e: Throwable) {
    Result.failure(e.toAppError())
}
