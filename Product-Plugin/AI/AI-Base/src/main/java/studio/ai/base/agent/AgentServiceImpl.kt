package studio.ai.base.agent

import android.os.Handler
import android.os.Looper
import android.util.Log
import com.rapid.api.ext.framework.BaseService
import studio.ai.base.api.AIBaseKeys
import studio.ai.base.api.LLMTaskType
import studio.ai.base.api.agent.AgentService
import studio.ai.base.api.agent.AgentTool
import studio.ai.base.api.page.AIPageController
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference

class AgentServiceImpl : BaseService(), AgentService {
    private val tools = CopyOnWriteArrayList<AgentTool>()
    private val running = AtomicBoolean(false)
    private val currentExecutor = AtomicReference<AgentExecutor?>(null)

    override fun registerTool(tool: AgentTool) {
        tools.removeAll { it.toolId == tool.toolId }
        tools.add(tool)
    }

    override fun unregisterTool(toolId: String) {
        tools.removeAll { it.toolId == toolId }
    }

    override fun getTools(): MutableList<AgentTool> = ArrayList(tools)

    override fun chat(userMessage: String, controller: AIPageController, onComplete: Runnable?) {
        Log.d(
            TAG,
            "[DEBUG] chat called, onComplete=${if (onComplete != null) "non-null" else "null"}, thread=${Thread.currentThread().name}"
        )
        if (running.getAndSet(true)) {
            Log.w(TAG, "[DEBUG] chat already running, returning early")
            return
        }

        try {
            val llmService = getService(AIBaseKeys.LLM_SERVICE)
            val client = llmService.getClient(LLMTaskType.CHAT)

            // 获取项目类型信息，构建系统提示词
            val projectFramework = getProjectFramework()
            val manager = projectFramework?.activeManager
            val projectTypeName = manager?.typeDescription?.name
            val projectTypeId = manager?.identifier
            val systemPrompt = SystemPromptBuilder.build(projectTypeName, projectTypeId)

            val executor = AgentExecutor(
                client = client,
                tools = ArrayList(tools),
                controller = controller,
                systemPrompt = systemPrompt,
                onFinish = {
                    Log.d(
                        TAG,
                        "[DEBUG] onFinish called, onComplete=${if (onComplete != null) "non-null" else "null"}, thread=${Thread.currentThread().name}"
                    )
                    currentExecutor.set(null)
                    running.set(false)
                    if (onComplete != null) {
                        Log.d(TAG, "[DEBUG] posting onComplete to main handler")
                        Handler(Looper.getMainLooper()).post(onComplete)
                    }
                }
            )
            currentExecutor.set(executor)

            Thread(executor::execute, "AgentExecutor").start()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to start chat", e)
            currentExecutor.set(null)
            running.set(false)
            if (onComplete != null) {
                Handler(Looper.getMainLooper()).post(onComplete)
            }
        }
    }

    companion object {
        private const val TAG = "AgentServiceImpl"
    }

    override fun cancel() {
        currentExecutor.get()?.cancel()
    }

    override fun isRunning(): Boolean = running.get()
}
