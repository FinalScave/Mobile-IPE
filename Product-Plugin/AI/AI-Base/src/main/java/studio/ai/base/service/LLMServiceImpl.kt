package studio.ai.base.service

import com.rapid.api.ext.framework.BaseService
import studio.ai.base.api.AIBaseKeys
import studio.ai.base.api.LLMService
import studio.ai.base.api.LLMTaskType
import studio.ai.base.client.ChatClient
import studio.ai.base.setting.model.LLMConfig
import studio.ai.base.setting.model.LLMInfo
import studio.ai.base.setting.model.LLMTaskTypeConfig

class LLMServiceImpl : BaseService(), LLMService {
    @set:Synchronized
    private var modelsConfig: LLMConfig? = null

    @set:Synchronized
    private var taskTypeModels: LLMTaskTypeConfig? = null

    private fun getModelConfig(llmTaskType: LLMTaskType): LLMInfo {
        if (taskTypeModels == null || taskTypeModels?.tasks?.containsKey(llmTaskType) == false) {
            throw IllegalStateException("No model found for task type $llmTaskType")
        }

        val modelName = taskTypeModels!!.tasks[llmTaskType]?.modelIDName
        val model = modelsConfig?.models?.firstOrNull() { it.name == modelName }
        return model ?: throw IllegalStateException("No model found for name $modelName")
    }

    override fun getClient(llmTaskType: LLMTaskType): ChatClient =
        getModelConfig(llmTaskType).let { model ->
            ChatClient(
                baseUrl = model.baseUrl,
                apiKey = model.apiKey,
                model = model.modelName,
                temperature = 1.0,
                returnThinking = model.returnThinking,
                reasoningEffort = model.reasoningEffort.takeIf { it.isNotEmpty() },
            )
        }

    override fun reloadConfig() {
        modelsConfig = LLMConfig.load(sharedPreferences)
        taskTypeModels = LLMTaskTypeConfig.load(sharedPreferences)
    }

    override fun isAIConfigured(): Boolean {
        val configExists =
            modelsConfig?.models?.isNotEmpty() == true && taskTypeModels?.tasks?.isNotEmpty() == true
        val pluginLoaded = try {
            getService(AIBaseKeys.LLM_SERVICE) != null
        } catch (e: Exception) {
            false
        }
        return configExists && pluginLoaded
    }
}
