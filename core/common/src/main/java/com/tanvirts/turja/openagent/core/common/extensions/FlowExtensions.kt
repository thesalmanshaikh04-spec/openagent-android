package com.tanvirts.turja.openagent.core.common.extensions

import com.tanvirts.turja.openagent.core.common.result.AppError
import com.tanvirts.turja.openagent.core.common.result.AppResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart

fun <T> Flow<T>.asAppResult(): Flow<AppResult<T>> =
    map<T, AppResult<T>> { AppResult.Success(it) }
        .onStart { emit(AppResult.Loading) }
        .catch { e ->
            val error = when (e) {
                is java.net.SocketTimeoutException -> AppError.Timeout()
                is java.net.UnknownHostException -> AppError.Network(message = "Unknown host")
                is java.io.IOException -> AppError.Network(message = e.message ?: "IO error")
                else -> AppError.Unknown(throwable = e)
            }
            emit(AppResult.Error(error))
        }

fun <T> Flow<T>.catchToAppResult(): Flow<AppResult<T>> =
    map<T, AppResult<T>> { AppResult.Success(it) }
        .catch { e ->
            emit(AppResult.Error(AppError.Unknown(throwable = e)))
        }
