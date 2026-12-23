package studio.ai.base.client

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.Call
import okhttp3.Callback
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okio.BufferedSource
import studio.ai.base.client.model.ChatCompletionRequest
import studio.ai.base.client.model.ChatCompletionResponse
import studio.ai.base.client.model.RequestMessage
import studio.ai.base.client.model.StreamOptions
import studio.ai.base.client.model.ToolCall
import studio.ai.base.client.model.ToolDefinition
import java.io.IOException
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference

data class AiResult(
    val text: String? = null,
    val reasoningContent: String? = null,
    val toolCalls: List<ToolCall> = emptyList(),
    val finishReason: String? = null,
) {
    fun hasToolCalls(): Boolean = toolCalls.isNotEmpty()
}

interface StreamingChatHandler {
    fun onPartialThinking(text: String)
    fun onPartialResponse(text: String)
    fun onComplete(response: AiResult)
    fun onError(error: Throwable)
}

class ChatApiException(val statusCode: Int, val responseBody: String) :
    RuntimeException("HTTP $statusCode: $responseBody")

private val jsonParser = Json {
    ignoreUnknownKeys = true
    encodeDefaults = true
    explicitNulls = false
}

open class ChatClient(
    private val baseUrl: String,
    private val apiKey: String,
    private val model: String,
    private val temperature: Double = 1.0,
    private val reasoningEffort: String? = null,
    private val returnThinking: Boolean = false,
    connectTimeoutSeconds: Long = 10,
    readTimeoutSeconds: Long = 300,
) {
    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(connectTimeoutSeconds, TimeUnit.SECONDS)
        .readTimeout(readTimeoutSeconds, TimeUnit.SECONDS)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    /**
     * 同步调用 Chat Completion API。
     */
    open fun chat(
        messages: List<RequestMessage>,
        tools: List<ToolDefinition>? = null,
    ): AiResult {
        val request = ChatCompletionRequest(
            model = model,
            messages = messages,
            temperature = temperature,
            stream = false,
            tools = tools?.takeIf { it.isNotEmpty() },
            reasoningEffort = reasoningEffort,
        )

        val body = jsonParser.encodeToString(request)
        val httpRequest = buildHttpRequest(body)

        val response = httpClient.newCall(httpRequest).execute()
        response.use {
            if (!it.isSuccessful) {
                val errorBody = it.body?.string() ?: ""
                throw ChatApiException(it.code, errorBody)
            }
            return parseNonStreamingResponse(it)
        }
    }

    /**
     * 异步流式调用 Chat Completion API。
     */
    open fun chatStream(
        messages: List<RequestMessage>,
        tools: List<ToolDefinition>? = null,
        handler: StreamingChatHandler,
    ) {
        val request = ChatCompletionRequest(
            model = model,
            messages = messages,
            temperature = temperature,
            stream = true,
            tools = tools?.takeIf { it.isNotEmpty() },
            reasoningEffort = reasoningEffort,
            streamOptions = StreamOptions(includeUsage = true),
        )

        val body = jsonParser.encodeToString(request)
        val httpRequest = buildHttpRequest(body)

        httpClient.newCall(httpRequest).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                if (!call.isCanceled()) {
                    handler.onError(e)
                }
            }

            override fun onResponse(call: Call, response: Response) {
                response.use {
                    if (!it.isSuccessful) {
                        val errorBody = it.body?.string() ?: ""
                        handler.onError(ChatApiException(it.code, errorBody))
                        return
                    }

                    val responseBody = it.body
                    if (responseBody == null) {
                        handler.onError(IOException("Empty response body"))
                        return
                    }

                    try {
                        parseSseStream(responseBody.source(), call, handler)
                    } catch (e: Exception) {
                        if (!call.isCanceled()) {
                            handler.onError(e)
                        }
                    }
                }
            }
        })
    }

    private fun parseSseStream(
        source: BufferedSource,
        call: Call,
        handler: StreamingChatHandler,
    ) {
        val aggregatedText = StringBuilder()
        val aggregatedReasoning = StringBuilder()
        // 流式工具调用增量聚合：index -> (id, name, argumentsBuilder)
        val toolCallAggregator = mutableMapOf<Int, Triple<String, String, StringBuilder>>()
        val finishReasonHolder = arrayOfNulls<String>(1)

        var event: String? = null
        val data = StringBuilder()

        while (!source.exhausted() && !call.isCanceled()) {
            val line = source.readUtf8Line() ?: break

            if (line.isEmpty()) {
                if (data.isNotEmpty()) {
                    var eventData = data.toString()
                    if (eventData.endsWith("\n")) {
                        eventData = eventData.substring(0, eventData.length - 1)
                    }

                    if (eventData == "[DONE]") {
                        break
                    }

                    processStreamChunk(
                        eventData, handler,
                        aggregatedText, aggregatedReasoning, toolCallAggregator,
                        finishReasonHolder
                    )

                    event = null
                    data.setLength(0)
                }
                continue
            }

            if (line.startsWith("event:")) {
                event = line.substring(6).trim()
            } else if (line.startsWith("data:")) {
                data.append(line.substring(5).trim()).append("\n")
            }
            // 注释行（以 : 开头）忽略
        }

        // 构建最终结果
        val toolCalls = toolCallAggregator.entries
            .sortedBy { it.key }
            .map { (index, triple) ->
                ToolCall(
                    id = triple.first,
                    function = studio.ai.base.client.model.FunctionCall(
                        name = triple.second,
                        arguments = triple.third.toString(),
                    ),
                    index = index,
                )
            }

        val result = AiResult(
            text = aggregatedText.toString().takeIf { it.isNotEmpty() },
            reasoningContent = aggregatedReasoning.toString().takeIf { it.isNotEmpty() },
            toolCalls = toolCalls,
            finishReason = finishReasonHolder[0],
        )

        handler.onComplete(result)
    }

    private fun processStreamChunk(
        chunkData: String,
        handler: StreamingChatHandler,
        aggregatedText: StringBuilder,
        aggregatedReasoning: StringBuilder,
        toolCallAggregator: MutableMap<Int, Triple<String, String, StringBuilder>>,
        finishReasonHolder: Array<String?>,
    ) {
        val chunk = try {
            jsonParser.decodeFromString<ChatCompletionResponse>(chunkData)
        } catch (e: Exception) {
            return // 忽略无法解析的 chunk
        }

        val choice = chunk.choices.firstOrNull() ?: return
        choice.finishReason?.let { finishReasonHolder[0] = it }
        val delta = choice.delta ?: return

        // 推理内容
        delta.reasoningContent?.let { reasoning ->
            if (reasoning.isNotEmpty()) {
                aggregatedReasoning.append(reasoning)
                handler.onPartialThinking(reasoning)
            }
        }

        // 正文内容
        delta.content?.let { content ->
            if (content.isNotEmpty()) {
                aggregatedText.append(content)
                handler.onPartialResponse(content)
            }
        }

        // 工具调用增量聚合
        delta.toolCalls?.forEach { tc ->
            val index = tc.index ?: 0
            val existing = toolCallAggregator[index]
            if (existing == null) {
                // 新的工具调用
                toolCallAggregator[index] = Triple(
                    tc.id ?: "",
                    tc.function.name ?: "",
                    StringBuilder(tc.function.arguments ?: "")
                )
            } else {
                // 追加 arguments
                tc.function.arguments?.let { existing.third.append(it) }
            }
        }
    }

    private fun parseNonStreamingResponse(response: Response): AiResult {
        val body = response.body?.string() ?: throw IOException("Empty response body")
        val parsed = jsonParser.decodeFromString<ChatCompletionResponse>(body)
        val choice = parsed.choices.firstOrNull()
        val message = choice?.message

        return AiResult(
            text = message?.content,
            reasoningContent = message?.reasoningContent,
            toolCalls = message?.toolCalls ?: emptyList(),
            finishReason = choice?.finishReason,
        )
    }

    private fun buildHttpRequest(body: String): Request {
        val url = buildUrl()
        return Request.Builder()
            .url(url)
            .addHeader("Authorization", "Bearer $apiKey")
            .addHeader("Content-Type", "application/json")
            .post(body.toRequestBody(jsonMediaType))
            .build()
    }

    private fun buildUrl(): String {
        val base = baseUrl.trimEnd('/')
        return "$base/chat/completions"
    }
}
