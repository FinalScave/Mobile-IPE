package com.qiplat.develop.framework.program.inner;

import com.rapid.api.ext.framework.BaseAction
import com.rapid.api.framework.program.builtin.LoadBuiltinProgramAction
import com.rapid.framework.program.android.app.PluginApplication
import com.rapid.framework.program.jvm.model.PluginModel
import com.rapid.program.impl.android.wrapper.AndroidPluginDescriptor
import com.rapid.program.impl.android.wrapper.AndroidPluginWrapper
import com.rapid.program.impl.manager.ProgramManagerImpl
import com.rapid.util.file.StreamUtils
import com.tiecode.TiecodePluginApplication
import studio.ai.base.AIPluginApplication
import studio.androjs.AndroJsApplication

class LoadBuiltinProgramActionImpl : BaseAction(), LoadBuiltinProgramAction {
    private fun loadBuiltinProgram(configJSONFile: String, pluginApplication: PluginApplication) {
        //在结绳时应该加载结绳的插件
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
        //在结绳时应该加载结绳的插件
        loadBuiltinProgram("META-INF/program-tiecode.json", TiecodePluginApplication())
        // 加载AndroJs插件
        loadBuiltinProgram("META-INF/program-js.json", AndroJsApplication())
        // 加载AI基础插件
//        loadBuiltinProgram("META-INF/program-ai-base.json", AIPluginApplication())
    }
}
