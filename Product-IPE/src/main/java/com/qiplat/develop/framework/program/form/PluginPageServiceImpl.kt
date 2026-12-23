package com.qiplat.develop.framework.program.form

import android.content.Intent
import com.rapid.api.Platform
import com.rapid.api.component.page.ActivityResultCallback
import com.rapid.api.component.page.plugin.PluginPage
import com.rapid.api.ext.app.CallbackContext
import com.rapid.api.framework.program.ProgramActionKeys
import com.rapid.api.framework.program.form.PluginPageService
import com.rapid.framework.Rapid

class PluginPageServiceImpl : PluginPageService {
    init {
        val framework = Rapid.getInstance()
        framework.registerAction(
            ProgramActionKeys.START_PLUGIN_PAGE,
            StartPluginPageActionImpl()
        )
        framework.registerAction(
            ProgramActionKeys.START_PLUGIN_PAGE2,
            StartPluginPageAction2Impl()
        )
        framework.registerAction(
            ProgramActionKeys.START_PLUGIN_PAGE3,
            StartPluginPageAction3Impl()
        )
        framework.registerAction(
            ProgramActionKeys.START_PLUGIN_PAGE4,
            StartPluginPageAction4Impl()
        )
    }

    override fun dispose() {

    }

    override fun startPluginPage(pageClass: Class<out PluginPage>) {
        Platform.getFramework().performAction1(ProgramActionKeys.START_PLUGIN_PAGE, pageClass)
    }

    override fun startPluginPage(pageClass: Class<out PluginPage>, data: Intent) {
        Platform.getFramework().performAction2(ProgramActionKeys.START_PLUGIN_PAGE2, pageClass, data)
    }

    override fun startPluginPageForResult(
        pageClass: Class<out PluginPage>,
        requestCode: Int,
        callback: ActivityResultCallback?
    ) {
        Platform.getFramework().performAction2(ProgramActionKeys.START_PLUGIN_PAGE3, pageClass, requestCode)
        callback?.let {
            CallbackContext.getInstance().pushCallback(
                CallbackContext.TAG_ACTIVITY_RESULT,
                Platform.getActivity(),
                it,
                requestCode
            )
        }
    }

    override fun startPluginPageForResult(
        pageClass: Class<out PluginPage>,
        requestCode: Int,
        data: Intent,
        callback: ActivityResultCallback?
    ) {
        Platform.getFramework()
            .performAction3(ProgramActionKeys.START_PLUGIN_PAGE4, pageClass, requestCode, data)
        callback?.let {
            CallbackContext.getInstance().pushCallback(
                CallbackContext.TAG_ACTIVITY_RESULT,
                Platform.getActivity(),
                it,
                requestCode
            )
        }
    }
}