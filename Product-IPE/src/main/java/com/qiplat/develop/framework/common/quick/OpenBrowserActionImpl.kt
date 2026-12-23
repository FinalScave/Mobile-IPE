package com.qiplat.develop.framework.common.quick

import android.content.Intent
import com.qiplat.develop.page.module.browser.Browser
import com.rapid.api.ext.framework.BaseObject
import com.rapid.api.framework.common.intent.IntentKeys
import com.rapid.api.framework.common.quick.OpenBrowserAction
import com.rapid.api.component.page.AnimActionablePage

class OpenBrowserActionImpl : BaseObject(), OpenBrowserAction {
    override fun perform(arg: String) {
        val activity = getAppCompatActivity()
        val intent = Intent(activity, Browser::class.java)
        intent.putExtra(IntentKeys.WEB_URL, arg)
        if (activity is AnimActionablePage) {
            activity.mStartActivity(intent)
        } else {
            activity.startActivity(intent)
        }
    }
}