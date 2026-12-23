package com.qiplat.develop.framework.program.form

import android.content.Intent
import com.rapid.android.ui.app.SimplePluginPage
import com.qiplat.develop.page.module.program.SimplePluginActivity
import com.qiplat.develop.page.module.program.RapidPluginActivity
import com.rapid.api.component.page.plugin.PluginPage
import com.rapid.api.component.page.AnimActionablePage
import com.rapid.api.ext.framework.BaseAction
import com.rapid.api.framework.common.intent.IntentKeys
import com.rapid.api.framework.program.form.StartPluginPageAction3
import com.rapid.framework.program.jvm.IPluginClassLoader

class StartPluginPageAction3Impl : BaseAction(), StartPluginPageAction3 {
    override fun perform(pageClass: Class<out PluginPage>, requestCode: Int) {
        val activity = getActivity()
        val intent = if (SimplePluginPage::class.java.isAssignableFrom(pageClass)) {
            Intent(activity, SimplePluginActivity::class.java)
        } else {
            Intent(activity, RapidPluginActivity::class.java)
        }.apply {
            putExtra(IntentKeys.PLUGIN_PAGE_CLASS, pageClass.name)
            val classLoader = pageClass.classLoader
            if (classLoader is IPluginClassLoader<*, *>) {
                putExtra(IntentKeys.PLUGIN_ID, classLoader.getPluginWrapper().getModel().id)
            }
        }
        if (activity is AnimActionablePage) {
            activity.mStartActivityForResult(intent, requestCode)
        } else {
            activity.startActivityForResult(intent, requestCode)
        }
    }

}