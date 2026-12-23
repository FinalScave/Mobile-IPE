package com.qiplat.cloud.api.dsl

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch

suspend inline fun <R> Flow<R>.then(
    crossinline callback: UseCaseCallback<R>.() -> Unit
) {
    val wrapper = UseCaseCallback<R>()
    callback(wrapper)
    this.catch { e ->
        withUIContext {
            wrapper.onFailure(e)
        }
    }.collect {
        when (it != null) {
            true -> wrapper.onSuccess(it)
            else -> wrapper.onFailure(
                IllegalStateException("result is null")
            )
        }
    }
}

class UseCaseCallback<T> {
    var onSuccess: (T) -> Unit = {}
    var onFailure: (Throwable) -> Unit = {}

    fun onSuccess(lambda: (T) -> Unit) {
        this.onSuccess = lambda
    }

    fun onFailure(lambda: (Throwable) -> Unit) {
        this.onFailure = lambda
    }
}