package com.rapid.program.impl.js.x5.module

import android.content.Context
import com.rapid.api.Platform
import com.rapid.api.framework.common.CommonServiceKeys
import com.rapid.boot.annotation.JSModule

@JSModule
class App(applicationContext: Context?): Module(applicationContext) {

    fun isDarkTheme(): Boolean {
        return Platform.getService(CommonServiceKeys.APP_THEME).isDarkTheme
    }

    fun isLightTheme(): Boolean {
        return !isDarkTheme()
    }
}