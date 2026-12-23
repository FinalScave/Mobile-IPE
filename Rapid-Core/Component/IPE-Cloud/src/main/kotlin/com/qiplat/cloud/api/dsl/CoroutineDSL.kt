package com.qiplat.cloud.api.dsl

import android.content.Context
import android.widget.Toast
import com.google.protobuf.Message
import com.qiplat.cloud.api.data.CloudResponse
import com.qiplat.cloud.protocol.IPE
import com.qiplat.cloud.service.BuildConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

suspend inline fun <T> withUIContext(noinline block: suspend CoroutineScope.() -> T): T =
    withContext(Dispatchers.Main, block)

fun <T> launch(
    scope: CoroutineScope,
    block: () -> T
): Step<T> {
    return Step(scope, block)
}

fun StepCallback<*>.defaultFailure(context: Context?) {
    onFailure {
        Toast.makeText(context, "请求失败", Toast.LENGTH_SHORT).show()
        if (BuildConfig.DEBUG) {
            it.printStackTrace()
        }
    }
}

fun StepCallback<CloudResponse<Message>>.defaultSuccess(context: Context?) {
    onSuccess {
        Toast.makeText(context, it.getMessage(), Toast.LENGTH_SHORT).show()
    }
}

class Step<T>(var scope: CoroutineScope, var action: () -> T) {
    var callback: StepCallback<T>? = null

    inline fun then(lambda: StepCallback<T>.() -> Unit) {
        val newCallback = StepCallback<T>()
        lambda.invoke(newCallback)
        this.callback = newCallback
        scope.launch {
            try {
                val res = action.invoke()
                withUIContext {
                    callback?.onSuccess?.invoke(res)
                }
            } catch (e: Throwable) {
                withUIContext {
                    callback?.onFailure?.invoke(e)
                }
            } finally {
                withUIContext {
                    callback?.onFinally?.invoke()
                }
            }
        }
    }
}

class StepCallback<T> {
    var onSuccess: ((T) -> Unit)? = null
    var onFailure: ((Throwable) -> Unit)? = null
    var onFinally: (() -> Unit)? = null

    fun onSuccess(lambda: (T) -> Unit) {
        this.onSuccess = lambda
    }

    fun onFailure(lambda: (Throwable) -> Unit) {
        this.onFailure = lambda
    }

    fun onFinally(lambda: () -> Unit) {
        this.onFinally = lambda
    }
}