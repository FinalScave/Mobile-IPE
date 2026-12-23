package studio.ai.base.setting.model

import com.rapid.framework.Rapid
import com.rapid.framework.data.SharedPreferences
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import studio.ai.base.api.AIBaseKeys
import studio.ai.base.api.LLMTaskType
import studio.ai.base.setting.AISettingsSPKeys

private fun reloadLLMServiceConfig() {
    Rapid.getInstance().getService(AIBaseKeys.LLM_SERVICE).reloadConfig()
}

@Serializable
data class LLMInfo(
    val name: String, // 用户自定义ID，不可重复
    val modelName: String, // 模型名称
    val baseUrl: String,
    val apiKey: String,
    val returnThinking: Boolean = false, // 是否返回推理思考内容
    val reasoningEffort: String = "", // 推理努力程度: "low", "medium", "high"，空字符串表示不设置
)

@Serializable
data class LLMConfig(
    val models: List<LLMInfo>,
) {
    fun save(sharedPreferences: SharedPreferences) {
        sharedPreferences.putString(
            AISettingsSPKeys.LLM.MODELS,
            Json.encodeToString(this)
        )
        sharedPreferences.commit()
        reloadLLMServiceConfig()
    }

    companion object {
        val EMPTY = LLMConfig(
            models = emptyList()
        )

        fun load(sharedPreferences: SharedPreferences): LLMConfig {
            val json = sharedPreferences.getString(AISettingsSPKeys.LLM.MODELS, null)
            return if (json.isNullOrEmpty()) {
                EMPTY
            } else {
                Json.decodeFromString(json)
            }
        }
    }
}

@Serializable
data class LLMTaskTypeInfo(
    val taskName: String,
    val modelIDName: String
)

@Serializable
data class LLMTaskTypeConfig(
    val tasks: Map<LLMTaskType, LLMTaskTypeInfo>
) {
    fun save(sharedPreferences: SharedPreferences) {
        sharedPreferences.putString(
            AISettingsSPKeys.LLM.TASK_TYPE_CONFIG,
            Json.encodeToString(this)
        )
        sharedPreferences.commit()
        reloadLLMServiceConfig()
    }

    companion object {
        val EMPTY = LLMTaskTypeConfig(tasks = emptyMap())

        fun load(sharedPreferences: SharedPreferences): LLMTaskTypeConfig {
            val json = sharedPreferences.getString(AISettingsSPKeys.LLM.TASK_TYPE_CONFIG, null)
            return if (json.isNullOrEmpty()) {
                LLMTaskTypeConfig.EMPTY
            } else {
                Json.decodeFromString(json)
            }
        }
    }
}
