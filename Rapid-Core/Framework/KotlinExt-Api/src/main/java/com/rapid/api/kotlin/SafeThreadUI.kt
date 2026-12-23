package com.rapid.api.kotlin

import android.app.Activity
import android.os.Looper
import com.rapid.framework.BackgroundTask

fun isMainThread(): Boolean {
    return Looper.getMainLooper().thread == Thread.currentThread()
}

/**
 * 判断当前线程是否为主线程，如果不是则提交到主线程更新UI
 */
fun runSafeUI(context: Activity, block: () -> Unit) {
    if (isMainThread()) {
        block()
    } else {
        context.runOnUiThread(block)
    }
}

fun runSafeBlocking(block: () -> Unit) {
    if (isMainThread()) {
        BackgroundTask.getInstance().execute {
            block()
        }
    } else {
        block()
    }
}