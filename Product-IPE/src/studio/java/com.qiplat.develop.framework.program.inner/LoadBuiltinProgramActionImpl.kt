package com.qiplat.develop.framework.program.inner;

import com.qiplat.ai.android_assistant.AndroidAssistantPluginApplication
import com.qiplat.develop.BuildConfig
import com.rapid.api.ext.framework.BaseAction
import com.rapid.api.framework.program.builtin.LoadBuiltinProgramAction
import com.rapid.framework.program.android.app.PluginApplication
import com.rapid.program.impl.android.wrapper.AndroidPluginDescriptor
import com.rapid.program.impl.android.wrapper.AndroidPluginWrapper
import com.rapid.framework.program.jvm.model.PluginModel
import com.rapid.program.impl.manager.ProgramManagerImpl
import com.rapid.util.file.StreamUtils
import studio.ai.base.AIPluginApplication
import studio.java.JavaPluginApplication

class LoadBuiltinProgramActionImpl : BaseAction(), LoadBuiltinProgramAction {
    private fun loadBuiltinProgram(configJSONFile: String, pluginApplication: PluginApplication) {
        val appClassLoader = javaClass.classLoader ?: return
        appClassLoader.getResourceAsStream(configJSONFile)?.let {
            StreamUtils.readStream(it)?.let { text ->
                val model = PluginModel().apply { readJSONString(text) }
                val descriptor = AndroidPluginDescriptor().apply {
                    this.classLoader = appClassLoader
                }
                ProgramManagerImpl.getInstance()
                    .addProgram(AndroidPluginWrapper(model, descriptor, pluginApplication))
            }
        }
    }

    override fun perform() {
        // 加载标准java开发插件
        loadBuiltinProgram("META-INF/program-java.json", JavaPluginApplication())
        loadBuiltinProgram("META-INF/program-ai-base.json", AIPluginApplication())
        loadBuiltinProgram(
            "META-INF/program-ai-android-assistant.json",
            AndroidAssistantPluginApplication()
        )
    }
}
