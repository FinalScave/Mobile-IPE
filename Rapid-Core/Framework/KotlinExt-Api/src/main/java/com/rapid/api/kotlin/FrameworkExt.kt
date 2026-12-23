package com.rapid.api.kotlin

import com.rapid.api.Platform
import com.rapid.framework.data.Key
import com.rapid.framework.service.Service
import kotlin.reflect.KClass

fun <T: Service> getService(klass: KClass<T>): T = Platform.getService(Key(klass.java))

fun <T: Service> letService(key: Key<T>, block: (service: T) -> Unit) {
    Platform.withService(key, block)
}

fun <T: Service> letService(klass: KClass<T>, block: (service: T) -> Unit) {
    Platform.withService(Key(klass.java), block)
}

fun <T: Service> withService(key: Key<T>, block: T.() -> Unit) {
    Platform.withService(key, block)
}

fun <T: Service> withService(klass: KClass<T>, block: T.() -> Unit) {
    Platform.withService(Key(klass.java), block)
}

fun <T : Any> getData(klass: KClass<T>): T = Platform.getData(Key(klass.java))

fun <T> letData(key: Key<T>, block: (data: T) -> Unit) {
    block(Platform.getData(key))
}

fun <T : Any> letData(klass: KClass<T>, block: (data: T) -> Unit) {
    block(Platform.getData(Key(klass.java)))
}

fun <T> withData(key: Key<T>, block: T.() -> Unit) {
    block(Platform.getData(key))
}

fun <T : Any> withData(klass: KClass<T>, block: T.() -> Unit) {
    block(Platform.getData(Key(klass.java)))
}