package com.rapid.api.kotlin

import com.rapid.framework.extension.SafeCommand

/**
 * 对一个非空的对象要求安全落地运行，如果出错会给出是哪个插件
 * @param T 对象
 * @param block 代码
 */
fun <T> T.execSafe(block: (T) -> Unit) {
    SafeCommand.exec(this, block)
}

/**
 * 对一个非空的对象要求安全落地运行，并返回值，如果出错会给出是哪个插件
 * @param T 对象
 * @param block 代码
 */
fun <T, R> T.runSafe(block: (T) -> R) {
    SafeCommand.run(this, block)
}

/**
 * 对一个非空的对象要求安全落地运行（携带参数)，并返回值，如果出错会给出是哪个插件
 * @param T 对象
 * @param block 代码
 */
fun <T, A, R> T.runSafeWithArg(arg: A, block: (T, A) -> R) {
    SafeCommand.runWithArg(this, arg, block)
}

/**
 * 对一个可空的对象要求安全落地运行，如果出错会给出是哪个插件
 * @param T 对象
 * @param block 代码
 */
fun <T> T.runNullable(block: (T) -> Unit) {
    SafeCommand.runNullable(this, block)
}

/**
 * 对一个可空的对象要求运行不稳定的api，如果出错会自动忽略
 * @param T 对象
 * @param block 代码
 */
fun <T> T.runUnstable(block: (T) -> Unit) {
    SafeCommand.runUnstable(this, block)
}