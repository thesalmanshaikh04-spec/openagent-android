package com.tanvirts.turja.openagent.core.common.result

sealed interface AppResult<out T> {

    data class Success<T>(val data: T) : AppResult<T>

    data class Error(val error: AppError) : AppResult<Nothing>

    data object Loading : AppResult<Nothing>
}

fun <T> AppResult<T>.getOrNull(): T? = when (this) {
    is AppResult.Success -> data
    is AppResult.Error -> null
    is AppResult.Loading -> null
}

fun <T> AppResult<T>.getErrorOrNull(): AppError? = when (this) {
    is AppResult.Error -> error
    else -> null
}

fun <T> AppResult<T>.isSuccess(): Boolean = this is AppResult.Success

fun <T> AppResult<T>.isError(): Boolean = this is AppResult.Error

fun <T> AppResult<T>.isLoading(): Boolean = this is AppResult.Loading

fun <T, R> AppResult<T>.map(transform: (T) -> R): AppResult<R> = when (this) {
    is AppResult.Success -> AppResult.Success(transform(data))
    is AppResult.Error -> AppResult.Error(error)
    is AppResult.Loading -> AppResult.Loading
}

inline fun <T> AppResult<T>.onSuccess(action: (T) -> Unit): AppResult<T> {
    if (this is AppResult.Success) action(data)
    return this
}

inline fun <T> AppResult<T>.onError(action: (AppError) -> Unit): AppResult<T> {
    if (this is AppResult.Error) action(error)
    return this
}

inline fun <T> AppResult<T>.onLoading(action: () -> Unit): AppResult<T> {
    if (this is AppResult.Loading) action()
    return this
}
