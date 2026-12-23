package com.rapid.api.kotlin

import android.content.Intent
import com.rapid.api.component.page.ActivityResultCallback
import com.rapid.api.component.page.plugin.PluginPage
import com.rapid.api.ext.framework.BaseObject
import kotlin.reflect.KClass

fun BaseObject.startPluginPage(pageClass: KClass<out PluginPage>) =
    this.startPluginPage(pageClass.java)

fun BaseObject.startPluginPage(pageClass: KClass<out PluginPage>, intent: Intent) {
    this.startPluginPage(pageClass.java, intent)
}

fun BaseObject.startPluginPageForResult(
    pageClass: KClass<out PluginPage>,
    requestCode: Int,
    callback: ActivityResultCallback?
) {
    this.startPluginPageForResult(pageClass.java, requestCode, callback)
}

fun BaseObject.startPluginPageForResult(
    pageClass: KClass<out PluginPage>,
    requestCode: Int,
    intent: Intent,
    callback: ActivityResultCallback?
) {
    this.startPluginPageForResult(pageClass.java, requestCode, intent, callback)
}