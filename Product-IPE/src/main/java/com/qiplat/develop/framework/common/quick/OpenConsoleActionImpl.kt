package com.qiplat.develop.framework.common.quick

import android.content.ComponentName
import android.content.Intent
import com.rapid.api.ext.framework.BaseObject
import com.rapid.api.framework.common.quick.OpenConsoleAction
import com.rapid.api.component.page.AnimActionablePage
import jackpal.androidterm.RunScript

class OpenConsoleActionImpl : BaseObject(), OpenConsoleAction {

    override fun perform(arg: String) {
        // TODO: 修复启动控制台会询问启动哪个App的问题
        val activity = getAppCompatActivity()
        val intent = Intent(RunScript.ACTION_RUN_SCRIPT)
        val packageName = applicationContext.packageName
        intent.setComponent(ComponentName(packageName, RunScript::class.java.name))
        intent.putExtra(RunScript.EXTRA_INITIAL_COMMAND, "$arg;exit")
        if (activity is AnimActionablePage) {
            activity.mStartActivity(intent)
        } else {
            activity.startActivity(intent)
        }
    }

}