package studio.ai.base.agent

import android.util.Log
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonPrimitive
import studio.ai.base.api.agent.AgentTool
import studio.ai.base.api.page.AIPageController
import studio.ai.base.api.page.ToolStatus
import studio.ai.base.client.AiResult
import studio.ai.base.client.ChatClient
import studio.ai.base.client.StreamingChatHandler
import studio.ai.base.client.model.FunctionCall
import studio.ai.base.client.model.RequestMessage
import studio.ai.base.client.model.ToolCall
import studio.ai.base.client.model.ToolDefinition
import studio.ai.base.client.tool.ParsedTools
import studio.ai.base.client.tool.ToolExecutorEntry
import studio.ai.base.client.tool.ToolParser
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference
import studio.ai.base.api.page.ChatMessage as UIChatMessage

class AgentExecutor(
    private val client: ChatClient,
    private val tools: List<AgentTool>,
    private val controller: AIPageController,
    private val systemPrompt: String,
    private val onFinish: () -> Unit
) {
    companion object {
        private const val TAG = "AgentExecutor"
        private const val THINKING_ID = "__thinking__"
        private const val MAX_TOOL_ROUNDS = 30
        private const val DOOM_LOOP_THRESHOLD = 3
        private val lenientJson = Json { ignoreUnknownKeys = true }
        private val codeBlockRegex = Regex("```\\w*\\s*\\n([\\s\\S]*?)\\n\\s*```")
        // 豆包 Doubao: <|FunctionCallBegin|>[...]<|FunctionCallEnd|>
        private val functionCallTagRegex = Regex("<\\|FunctionCallBegin\\|>(.*?)<\\|FunctionCallEnd\\|>", RegexOption.DOT_MATCHES_ALL)
    }

    private val cancelled = AtomicBoolean(false)

    private data class ToolCallRecord(val name: String, val args: String)

    fun cancel() {
        cancelled.set(true)
    }

    fun execute() {
        try {
            doExecute()
        } catch (e: Exception) {
            if (!cancelled.get()) {
                Log.e(TAG, "Agent execution error", e)
                removeThinkingMessage()
                postAndWait {
                    controller.beginStreamResponse()
                    controller.appendStreamContent("执行出错: ${e.localizedMessage}")
                    controller.endStreamResponse()
                }
            }
        } finally {
            Log.d(TAG, "[DEBUG] execute finally block, calling onFinish, thread=${Thread.currentThread().name}")
            onFinish()
            Log.d(TAG, "[DEBUG] onFinish returned")
        }
    }

    private fun doExecute() {
        // 构建工具规格和执行器映射
        val parsedTools = ToolParser.parse(tools)
        val toolDefs: List<ToolDefinition> = parsedTools.definitions
        val toolExecutors: Map<String, ToolExecutorEntry> = parsedTools.executors

        // 构建消息历史，系统提示词拼接工具调用格式说明
        val effectiveSystemPrompt = if (toolDefs.isNotEmpty()) {
            systemPrompt + "\n\n" + buildToolInstructions(toolDefs)
        } else {
            systemPrompt
        }
        val messages = mutableListOf<RequestMessage>()
        messages.add(RequestMessage(role = "system", content = effectiveSystemPrompt))

        // 加入现有的对话历史（在 UI 线程读取，避免并发修改）
        val uiMessages = mutableListOf<UIChatMessage>()
        postAndWait {
            uiMessages.addAll(controller.messages)
        }
        for (msg in uiMessages) {
            when (msg) {
                is UIChatMessage.UserMessage -> messages.add(RequestMessage(role = "user", content = msg.content))
                is UIChatMessage.AssistantMessage -> {
                    if (msg.content.isNotEmpty()) {
                        messages.add(RequestMessage(role = "assistant", content = msg.content))
                    }
                }
                else -> { /* 跳过 ToolMessage 和 SystemMessage */ }
            }
        }

        // 单循环：流式请求 + finishReason 驱动工具调用
        var round = 0
        val recentToolCalls = mutableListOf<ToolCallRecord>()

        while (round < MAX_TOOL_ROUNDS && !cancelled.get()) {
            round++

            // 流式请求，传入工具定义
            var aiResult = doStreamOnce(messages, toolDefs.takeIf { it.isNotEmpty() }) ?: return

            // 标准 tool_calls 优先；没有时尝试从文本中提取（兼容推理模型在文本中输出工具调用）
            if (!aiResult.hasToolCalls() && !aiResult.text.isNullOrEmpty()) {
                val extracted = extractToolCallsFromText(aiResult.text!!, toolExecutors.keys)
                if (extracted.isNotEmpty()) {
                    Log.d(TAG, "从文本中提取到 ${extracted.size} 个工具调用")
                    aiResult = aiResult.copy(toolCalls = extracted)
                }
            }

            if (!aiResult.hasToolCalls()) {
                // 无工具调用，流式输出已完成，结束循环
                break
            }

            // 工具调用轮次：如果没有实际文本内容，移除空的 assistant 气泡
            if (aiResult.text.isNullOrEmpty()) {
                postAndWait {
                    val msgs = controller.messages
                    val lastAssistantIndex = msgs.indexOfLast { it is UIChatMessage.AssistantMessage }
                    if (lastAssistantIndex >= 0) {
                        controller.removeMessage(lastAssistantIndex)
                        controller.notifyMessageRemoved(lastAssistantIndex)
                    }
                }
            }

            // Doom loop 检测
            val currentCalls = aiResult.toolCalls.map { ToolCallRecord(it.function.name ?: "", it.function.arguments ?: "") }
            if (isDoomLoop(recentToolCalls, currentCalls)) {
                Log.w(TAG, "检测到 doom loop：连续 $DOOM_LOOP_THRESHOLD 次相同的工具调用，终止循环")
                postAndWait {
                    controller.beginStreamResponse()
                    controller.appendStreamContent("检测到重复工具调用循环，已自动终止。")
                    controller.endStreamResponse()
                }
                break
            }
            recentToolCalls.addAll(currentCalls)

            // 将 assistant 的文本和工具调用加入消息历史
            messages.add(RequestMessage(role = "assistant", content = aiResult.text, toolCalls = aiResult.toolCalls))
            executeToolRequests(aiResult.toolCalls, toolExecutors, messages)

            showThinkingMessage("正在分析工具结果...")
        }
    }

    /**
     * 检测 doom loop：最近的工具调用是否连续重复 DOOM_LOOP_THRESHOLD 次。
     */
    private fun isDoomLoop(recent: List<ToolCallRecord>, current: List<ToolCallRecord>): Boolean {
        if (current.isEmpty()) return false
        val threshold = DOOM_LOOP_THRESHOLD - 1 // recent 中需要连续出现 threshold-1 次
        if (recent.size < threshold * current.size) return false

        // 检查 recent 末尾是否连续 threshold-1 次与 current 完全相同
        for (i in 0 until threshold) {
            val offset = recent.size - (threshold - i) * current.size
            for (j in current.indices) {
                if (offset + j < 0 || offset + j >= recent.size) return false
                if (recent[offset + j] != current[j]) return false
            }
        }
        return true
    }

    /**
     * 动态生成工具调用格式说明，拼接到系统提示词中。
     * 明确告诉模型可用工具列表、调用格式和使用规则。
     */
    private fun buildToolInstructions(toolDefs: List<ToolDefinition>): String {
        return buildString {
            appendLine("# 工具调用")
            appendLine("你拥有以下工具。当需要使用工具时，请在回复中使用以下 JSON 代码块格式：")
            appendLine()
            appendLine("```json")
            appendLine("{\"name\": \"工具名称\", \"arguments\": {\"参数1\": \"值1\", \"参数2\": \"值2\"}}")
            appendLine("```")
            appendLine()
            appendLine("重要规则：")
            appendLine("- 工具调用必须使用上述 ```json 代码块格式")
            appendLine("- 每次回复最多调用一个工具")
            appendLine("- 输出工具调用后立即停止，等待系统返回工具执行结果")
            appendLine("- 绝对不要自行编造或猜测工具的执行结果")
            appendLine()
            appendLine("## 可用工具")
            for (def in toolDefs) {
                val func = def.function
                appendLine()
                appendLine("### ${func.name}")
                appendLine(func.description)
                if (func.parameters.properties.isNotEmpty()) {
                    appendLine("参数：")
                    for ((name, prop) in func.parameters.properties) {
                        val required = if (name in func.parameters.required) "必填" else "可选"
                        appendLine("- `$name`（$required）: ${prop.description}")
                    }
                }
            }
        }
    }

    /**
     * 从文本中提取工具调用（Fallback）。
     * 当模型不通过标准 tool_calls 字段返回工具调用时，尝试从文本中解析。
     *
     * 支持格式：
     * 1. Markdown 代码块：```json {"name":"tool","arguments":{...}} ```
     * 2. 豆包标记：<|FunctionCallBegin|>[{"name":"tool","params":{...}}]<|FunctionCallEnd|>
     */
    private fun extractToolCallsFromText(text: String, knownToolNames: Set<String>): List<ToolCall> {
        // 策略1：Markdown 代码块
        val fromCodeBlock = extractFromCodeBlocks(text, knownToolNames)
        if (fromCodeBlock.isNotEmpty()) return fromCodeBlock

        // 策略2：<|FunctionCallBegin|>...<|FunctionCallEnd|> 标记（豆包等）
        val fromTags = extractFromFunctionCallTags(text, knownToolNames)
        if (fromTags.isNotEmpty()) return fromTags

        return emptyList()
    }

    private fun extractFromCodeBlocks(text: String, knownToolNames: Set<String>): List<ToolCall> {
        val results = mutableListOf<ToolCall>()

        for (match in codeBlockRegex.findAll(text)) {
            val content = match.groupValues[1].trim()
            if (!content.startsWith("{") && !content.startsWith("[")) continue

            val jsonObjects = parseJsonToObjects(content)
            for (jsonObj in jsonObjects) {
                val toolCall = jsonObjectToToolCall(jsonObj, knownToolNames, results.size) ?: continue
                results.add(toolCall)
            }
        }

        return results
    }

    private fun extractFromFunctionCallTags(text: String, knownToolNames: Set<String>): List<ToolCall> {
        val results = mutableListOf<ToolCall>()

        for (match in functionCallTagRegex.findAll(text)) {
            val content = match.groupValues[1].trim()
            if (content.isEmpty()) continue

            val jsonObjects = parseJsonToObjects(content)
            for (jsonObj in jsonObjects) {
                val toolCall = jsonObjectToToolCall(jsonObj, knownToolNames, results.size) ?: continue
                results.add(toolCall)
            }
        }

        return results
    }

    /**
     * 将 JSON 字符串解析为 JsonObject 列表（支持单个对象或数组）。
     */
    private fun parseJsonToObjects(content: String): List<JsonObject> {
        return try {
            if (content.startsWith("[")) {
                lenientJson.decodeFromString<List<JsonObject>>(content)
            } else {
                listOf(lenientJson.decodeFromString<JsonObject>(content))
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    /**
     * 将 JsonObject 转换为 ToolCall（支持 arguments / params / parameters 作为参数字段名）。
     */
    private fun jsonObjectToToolCall(jsonObj: JsonObject, knownToolNames: Set<String>, index: Int): ToolCall? {
        val name = jsonObj["name"]?.jsonPrimitive?.content ?: return null
        if (name !in knownToolNames) return null

        val arguments = jsonObj["arguments"] ?: jsonObj["params"] ?: jsonObj["parameters"]
        val argsString = arguments?.toString() ?: "{}"

        return ToolCall(
            id = "text_call_${System.nanoTime()}_$index",
            function = FunctionCall(name = name, arguments = argsString),
            index = index,
        )
    }

    /**
     * 执行一次流式请求，返回 AiResult（含文本和工具调用），或 null（取消时）。
     */
    private fun doStreamOnce(
        messages: List<RequestMessage>,
        toolDefs: List<ToolDefinition>?
    ): AiResult? {
        val latch = CountDownLatch(1)
        val resultRef = AtomicReference<AiResult?>(null)
        val aggregatedText = StringBuilder()

        removeThinkingMessage()

        postAndWait {
            controller.beginStreamResponse()
        }

        client.chatStream(
            messages = messages,
            tools = toolDefs,
            handler = object : StreamingChatHandler {
                override fun onPartialThinking(text: String) {
                    if (!cancelled.get()) {
                        controller.appendThinkingContent(text)
                    }
                }

                override fun onPartialResponse(text: String) {
                    if (!cancelled.get()) {
                        controller.appendStreamContent(text)
                        aggregatedText.append(text)
                    }
                }

                override fun onComplete(response: AiResult) {
                    Log.d(TAG, "[DEBUG] onComplete called, finishReason=${response.finishReason}, thread=${Thread.currentThread().name}")
                    resultRef.set(response)
                    controller.endStreamResponse()
                    latch.countDown()
                }

                override fun onError(error: Throwable) {
                    Log.e(TAG, "Streaming error", error)
                    Log.d(TAG, "[DEBUG] onError called, thread=${Thread.currentThread().name}")
                    if (!cancelled.get()) {
                        controller.appendStreamContent("\n回答出错: ${error.localizedMessage}")
                        controller.endStreamResponse()
                    }
                    latch.countDown()
                }
            }
        )

        // 等待流式完成，仅保留总超时（5分钟），不使用空闲超时
        // 推理模型在文本输出后可能有较长延迟才触发 onComplete
        val maxWaitMs = 5 * 60 * 1000L
        val startTime = System.currentTimeMillis()

        while (true) {
            if (latch.await(1, TimeUnit.SECONDS)) {
                Log.d(TAG, "[DEBUG] stream completed via callback")
                break
            }
            if (cancelled.get()) {
                Log.d(TAG, "[DEBUG] stream cancelled")
                break
            }
            val elapsed = System.currentTimeMillis() - startTime
            if (elapsed > maxWaitMs) {
                Log.w(TAG, "Streaming response total timeout after ${elapsed}ms")
                controller.endStreamResponse()
                break
            }
        }

        if (cancelled.get()) return null

        // 优先使用 onComplete 的完整响应
        val completeResult = resultRef.get()
        if (completeResult != null) {
            return completeResult
        }

        // 兜底：onComplete 未触发（总超时），使用手动聚合的文本
        val text = aggregatedText.toString()
        Log.w(TAG, "[DEBUG] onComplete not received, using aggregated text (${text.length} chars)")
        return if (text.isNotEmpty()) AiResult(text = text) else null
    }

    /**
     * 执行所有工具调用请求，更新 UI 并将结果加入消息历史。
     */
    private fun executeToolRequests(
        toolCalls: List<ToolCall>,
        toolExecutors: Map<String, ToolExecutorEntry>,
        messages: MutableList<RequestMessage>
    ) {
        for (toolCall in toolCalls) {
            if (cancelled.get()) return

            val toolName = toolCall.function.name ?: "unknown"
            val executorEntry = toolExecutors[toolName]

            if (executorEntry == null) {
                messages.add(
                    RequestMessage(
                        role = "tool",
                        content = "未知工具: $toolName",
                        toolCallId = toolCall.id,
                    )
                )
                continue
            }

            val agentTool = executorEntry.toolInstance

            // UI 显示工具调用中（通过 controller.post 保证与 RecyclerView 布局同步）
            postAndWait {
                controller.addMessage(
                    UIChatMessage.ToolMessage(
                        content = "调用 ${agentTool.displayName}...",
                        toolName = toolName,
                        toolCallId = toolCall.id ?: "",
                        status = ToolStatus.INVOKING
                    )
                )
                controller.notifyMessageInserted(controller.messages.size - 1)
            }

            // 执行工具
            val result = try {
                ToolParser.execute(toolCall, executorEntry)
            } catch (e: Exception) {
                Log.e(TAG, "Tool execution error: $toolName", e)
                "工具执行失败: ${e.localizedMessage}"
            }

            // 更新 UI 显示工具结果
            postAndWait {
                val msgs = controller.messages
                val lastToolIndex = msgs.indexOfLast {
                    it is UIChatMessage.ToolMessage && it.toolCallId == toolCall.id
                }
                if (lastToolIndex >= 0) {
                    val failed = result.startsWith("工具执行失败") || result.startsWith("工具参数解析失败")
                    msgs[lastToolIndex] = UIChatMessage.ToolMessage(
                        content = "${agentTool.displayName} ${if (failed) "失败" else "完成"}",
                        toolName = toolName,
                        toolCallId = toolCall.id ?: "",
                        status = if (failed) ToolStatus.FAILED else ToolStatus.COMPLETED
                    )
                    controller.notifyMessagesChanged(lastToolIndex)
                }
            }

            // 将结果加入消息历史
            messages.add(
                RequestMessage(
                    role = "tool",
                    content = result,
                    toolCallId = toolCall.id,
                )
            )
        }
    }

    private fun showThinkingMessage(text: String) {
        postAndWait {
            controller.addMessage(
                UIChatMessage.ToolMessage(
                    content = text,
                    toolName = "",
                    toolCallId = THINKING_ID,
                    status = ToolStatus.INVOKING
                )
            )
            controller.notifyMessageInserted(controller.messages.size - 1)
        }
    }

    private fun removeThinkingMessage() {
        postAndWait {
            val msgs = controller.messages
            val index = msgs.indexOfLast {
                it is UIChatMessage.ToolMessage && it.toolCallId == THINKING_ID
            }
            if (index >= 0) {
                controller.removeMessage(index)
                controller.notifyMessageRemoved(index)
            }
        }
    }

    /**
     * 投递到 UI 线程并等待执行完毕，确保 RecyclerView 操作的顺序性。
     */
    private fun postAndWait(action: () -> Unit) {
        val latch = CountDownLatch(1)
        controller.post {
            action()
            latch.countDown()
        }
        if (!latch.await(10, TimeUnit.SECONDS)) {
            Log.w(TAG, "postAndWait timed out (10s)")
        }
    }
}
