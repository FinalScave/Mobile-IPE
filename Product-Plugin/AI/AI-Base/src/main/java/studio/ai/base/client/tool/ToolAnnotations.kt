package studio.ai.base.client.tool

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonPrimitive
import studio.ai.base.api.agent.AgentTool
import studio.ai.base.client.model.FunctionDefinition
import studio.ai.base.client.model.FunctionParameters
import studio.ai.base.client.model.ParameterProperty
import studio.ai.base.client.model.ToolCall
import studio.ai.base.client.model.ToolDefinition
import java.lang.reflect.Method

/**
 * 标记一个方法为 AI 可调用的工具函数。
 */
@Target(AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.RUNTIME)
annotation class Tool(val value: String)

/**
 * 标记工具方法参数的描述。
 */
@Target(AnnotationTarget.VALUE_PARAMETER)
@Retention(AnnotationRetention.RUNTIME)
annotation class P(val value: String)

data class ParsedTools(
    val definitions: List<ToolDefinition>,
    val executors: Map<String, ToolExecutorEntry>,
)

data class ToolExecutorEntry(
    val method: Method,
    val toolInstance: AgentTool,
)

private val lenientJson = Json { ignoreUnknownKeys = true }

object ToolParser {

    /**
     * 扫描所有 AgentTool 上的 @Tool 注解方法，生成 ToolDefinition 列表和执行器映射。
     */
    fun parse(tools: List<AgentTool>): ParsedTools {
        val definitions = mutableListOf<ToolDefinition>()
        val executors = mutableMapOf<String, ToolExecutorEntry>()

        for (tool in tools) {
            for (method in tool.javaClass.methods) {
                val toolAnnotation = method.getAnnotation(Tool::class.java) ?: continue

                val properties = mutableMapOf<String, ParameterProperty>()
                val required = mutableListOf<String>()
                val params = method.parameters

                for (param in params) {
                    val pAnnotation = param.getAnnotation(P::class.java)
                    val paramName = param.name
                    val paramType = mapJavaTypeToJsonType(param.type)

                    properties[paramName] = ParameterProperty(
                        type = paramType,
                        description = pAnnotation?.value ?: "",
                    )
                    required.add(paramName)
                }

                val funcDef = FunctionDefinition(
                    name = method.name,
                    description = toolAnnotation.value,
                    parameters = FunctionParameters(
                        properties = properties,
                        required = required,
                    ),
                )

                definitions.add(ToolDefinition(function = funcDef))
                method.isAccessible = true
                executors[method.name] = ToolExecutorEntry(method, tool)
            }
        }

        return ParsedTools(definitions, executors)
    }

    /**
     * 执行一个工具调用：从 ToolCall 的 JSON arguments 解析参数，通过反射调用方法。
     */
    fun execute(toolCall: ToolCall, executor: ToolExecutorEntry): String {
        val method = executor.method
        val instance = executor.toolInstance
        val argumentsJson = toolCall.function.arguments ?: "{}"

        val jsonObject = try {
            lenientJson.decodeFromString<JsonObject>(argumentsJson)
        } catch (e: Exception) {
            return "工具参数解析失败: JSON格式错误 - ${e.message}\n原始参数: $argumentsJson"
        }

        val params = method.parameters
        val args = arrayOfNulls<Any>(params.size)

        for (i in params.indices) {
            val paramName = params[i].name
            val jsonValue = jsonObject[paramName]?.jsonPrimitive?.content
            args[i] = convertJsonToJavaType(jsonValue, params[i].type)
        }

        val result = method.invoke(instance, *args)
        return result?.toString() ?: ""
    }

    private fun mapJavaTypeToJsonType(type: Class<*>): String = when (type) {
        String::class.java -> "string"
        Int::class.java, Integer::class.java -> "integer"
        Long::class.java, java.lang.Long::class.java -> "integer"
        Float::class.java, java.lang.Float::class.java -> "number"
        Double::class.java, java.lang.Double::class.java -> "number"
        Boolean::class.java, java.lang.Boolean::class.java -> "boolean"
        else -> "string"
    }

    private fun convertJsonToJavaType(value: String?, targetType: Class<*>): Any? {
        if (value == null) return null
        return when (targetType) {
            String::class.java -> value
            Int::class.java, Integer::class.java -> value.toIntOrNull() ?: 0
            Long::class.java, java.lang.Long::class.java -> value.toLongOrNull() ?: 0L
            Float::class.java, java.lang.Float::class.java -> value.toFloatOrNull() ?: 0f
            Double::class.java, java.lang.Double::class.java -> value.toDoubleOrNull() ?: 0.0
            Boolean::class.java, java.lang.Boolean::class.java -> value.toBooleanStrictOrNull() ?: false
            else -> value
        }
    }
}
