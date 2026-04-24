package com.tanvirts.turja.openagent.core.common.coroutines

import com.tanvirts.turja.openagent.core.common.dispatchers.DispatcherProvider
import com.tanvirts.turja.openagent.core.common.result.AppError
import com.tanvirts.turja.openagent.core.common.result.AppResult
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppCoroutineScope @Inject constructor(
    private val dispatcherProvider: DispatcherProvider
) {
    val ioScope = CoroutineScope(SupervisorJob() + dispatcherProvider.io)
    val defaultScope = CoroutineScope(SupervisorJob() + dispatcherProvider.default)
}

suspend fun <T> withIo(block: suspend CoroutineScope.() -> T): T =
    withContext(kotlinx.coroutines.Dispatchers.IO, block)

suspend fun <T> withDefault(block: suspend CoroutineScope.() -> T): T =
    withContext(kotlinx.coroutines.Dispatchers.Default, block)

inline fun <T, R> Flow<T>.mapResult(
    crossinline transform: suspend (T) -> R
): Flow<AppResult<R>> =
    map { value: T ->
        val result: AppResult<R> = AppResult.Success(transform(value))
        result
    }
        .catch { e ->
            emit(AppResult.Error(AppError.Unknown(throwable = e)))
        }

fun <T> Flow<T>.flowOnIo(dispatcherProvider: DispatcherProvider): Flow<T> =
    flowOn(dispatcherProvider.io)
