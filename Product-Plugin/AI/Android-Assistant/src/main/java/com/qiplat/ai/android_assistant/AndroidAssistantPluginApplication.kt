package com.qiplat.ai.android_assistant

import com.qiplat.ai.android_assistant.action.AISummaryCodeAction
import com.qiplat.ai.android_assistant.tool.GetCurrentFileTool
import com.qiplat.ai.android_assistant.tool.ListFilesTool
import com.qiplat.ai.android_assistant.tool.ReadFileTool
import com.qiplat.ai.android_assistant.tool.SearchFilesTool
import com.qiplat.ai.android_assistant.tool.WriteFileTool
import com.qiplat.ai.android_assistant.tool.EditFileTool
import com.rapid.api.framework.ServiceKeys
import com.rapid.framework.ContextFramework
import com.rapid.framework.Rapid
import com.rapid.framework.data.Key
import com.rapid.framework.program.android.DvmPluginDescriptor
import com.rapid.framework.program.android.app.PluginApplication
import com.rapid.framework.service.Service
import studio.ai.base.action.OpenAIPageAction
import studio.ai.base.api.AIBaseKeys
import studio.ai.base.page.AIPageFactory


class AndroidAssistantPluginApplication : PluginApplication() {
    override fun onInit(descriptor: DvmPluginDescriptor) {
        super.onInit(descriptor)
        framework.getService(ServiceKeys.MENU).apply {
            registerMenuActionAfter(AISummaryCodeAction(), OpenAIPageAction.ID)
        }
        framework.getService(ServiceKeys.PAGE).apply {
            registerToolPageFactory(AIPageFactory())
        }

        // 注册 Agent 工具
        val agentService = framework.getService(AIBaseKeys.AGENT_SERVICE)
        agentService.registerTool(GetCurrentFileTool())
        agentService.registerTool(ReadFileTool())
        agentService.registerTool(ListFilesTool())
        agentService.registerTool(SearchFilesTool())
        agentService.registerTool(WriteFileTool())
        agentService.registerTool(EditFileTool())
    }

    private val framework: ContextFramework
        get() = Rapid.getInstance()

    fun <T : Service?> getService(key: Key<T>): T {
        return framework.getService(key)
    }

    fun <T> getData(key: Key<T>?): T {
        return framework.getData(key)
    }
}
