package com.qiplat.develop.framework.common.theme

import android.app.Activity
import android.content.Intent
import com.rapid.api.ext.framework.BaseObject
import com.rapid.api.component.page.AnimActionablePage

abstract class ChangeModeAction : BaseObject() {

    protected fun startNew(activity: Activity) {
        val intent = Intent(activity, activity.javaClass)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
        if (activity is AnimActionablePage) {
            activity.mStartActivity(intent)
        } else {
            activity.startActivity(intent)
        }
    }
}