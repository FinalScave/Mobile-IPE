package com.qiplat.develop.framework.common.quick

import android.app.Activity
import android.content.Intent
import com.qiplat.develop.page.module.setting.AbstractSettings
import com.qiplat.develop.page.module.setting.AppSettings
import com.qiplat.develop.page.module.setting.ExtSettings
import com.rapid.api.Platform
import com.rapid.api.component.page.ActivityResultCallback
import com.rapid.api.component.page.AnimActionablePage
import com.rapid.api.component.widget.selector.FileSelector.FileCallback
import com.rapid.api.ext.app.CallbackContext
import com.rapid.api.framework.common.CommonActionKeys
import com.rapid.api.framework.common.CommonServiceKeys
import com.rapid.api.framework.common.intent.RequestCode
import com.rapid.api.framework.common.quick.QuickPageService
import com.rapid.api.framework.common.setting.SettingsBuilder
import com.rapid.framework.Rapid

class QuickPageServiceImpl : QuickPageService {
    init {
        val framework = Rapid.getInstance()
        framework.registerAction(CommonActionKeys.OPEN_CONSOLE, OpenConsoleActionImpl())
        framework.registerAction(CommonActionKeys.OPEN_FILE_SELECTOR, OpenFileSelectorActionImpl())
        framework.registerAction(
            CommonActionKeys.OPEN_FILE_SELECTOR2,
            OpenFileSelectorAction2Impl()
        )
        framework.registerAction(CommonActionKeys.OPEN_BROWSER, OpenBrowserActionImpl())
    }

    override fun dispose() {

    }

    override fun openConsole(command: String) {
        Rapid.getInstance().performAction1(
            CommonActionKeys.OPEN_CONSOLE, command
        )
    }

    override fun openFileSelector(suffixes: Array<out String>?, callback: FileCallback?) {
        Rapid.getInstance().performAction2(
            CommonActionKeys.OPEN_FILE_SELECTOR, RequestCode.SELECT_FILE, suffixes
        )
        CallbackContext.getInstance().pushCallback(
            CallbackContext.TAG_FILE_RESULT,
            null,
            callback,
            null
        )
    }

    override fun openFileSelector(
        suffixes: Array<out String>?,
        mode: Int,
        callback: FileCallback?
    ) {
        Rapid.getInstance().performAction3(
            CommonActionKeys.OPEN_FILE_SELECTOR2, RequestCode.SELECT_FILE, suffixes, mode
        )
        CallbackContext.getInstance().pushCallback(
            CallbackContext.TAG_FILE_RESULT,
            null,
            callback,
            null
        )
    }

    override fun openBrowser(url: String) {
        Rapid.getInstance().performAction1(
            CommonActionKeys.OPEN_BROWSER, url
        )
    }

    override fun startActivityForResult(
        intent: Intent?,
        requestCode: Int,
        callback: ActivityResultCallback?
    ) {
        val activity = Platform.getActivity()
        if (activity is AnimActionablePage) {
            (activity as AnimActionablePage).mStartActivityForResult(intent, requestCode)
        } else {
            activity.startActivityForResult(intent, requestCode)
        }
        CallbackContext.getInstance().pushCallback(
            CallbackContext.TAG_ACTIVITY_RESULT,
            activity,
            callback,
            requestCode
        )
    }

    override fun openSettingsPage(id: String?) {
        val activity = Platform.getActivity()
        if (id == SettingsBuilder.ID_ROOT) {
            val intent = Intent(activity, AppSettings::class.java)
            startActivity(activity, intent)
        } else {
            val settingsService = Platform.getService(CommonServiceKeys.SETTINGS)
            settingsService.getBuilder(id)?.apply {
                val title = asSubSettingsInfo.name
                val intent = Intent(activity, ExtSettings::class.java)
                intent.putExtra(AbstractSettings.ITEM_TITLE, title)
                intent.putExtra(AbstractSettings.BUILDER_ID, id)
                startActivity(activity, intent)
            }
        }
    }

    private fun startActivity(activity: Activity, intent: Intent?) {
        if (activity is AnimActionablePage) {
            (activity as AnimActionablePage).mStartActivity(intent)
        } else {
            activity.startActivity(intent)
        }
    }
}