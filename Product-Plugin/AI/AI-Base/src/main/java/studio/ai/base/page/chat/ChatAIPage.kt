package studio.ai.base.page.chat

import android.util.Log
import com.rapid.api.Platform
import studio.ai.base.api.AIBaseKeys
import studio.ai.base.api.page.AIPageType
import studio.ai.base.api.partial.AIInputPartial
import studio.ai.base.api.partial.AIMessagePartial
import studio.ai.base.page.BaseAIPage
import studio.ai.base.page.partial.ChatInputPartialImpl
import studio.ai.base.page.partial.MessagePartialImpl

class ChatAIPage : BaseAIPage() {
    override fun onGetPageType(): AIPageType = AIPageType.CHAT

    override fun createMessagePartial(): AIMessagePartial = MessagePartialImpl()

    override fun createInputPartial(): AIInputPartial = ChatInputPartialImpl()

    override fun onUserMessageSent(message: String) {
        try {
            val agentService = Platform.getService(AIBaseKeys.AGENT_SERVICE)
            if (!agentService.isRunning) {
                Log.d(TAG, "[DEBUG] disabling input, calling chat with onComplete callback")
                _inputPartial?.setEnabled(false)
                agentService.chat(message, controller) {
                    Log.d(TAG, "[DEBUG] onComplete callback invoked, thread=${Thread.currentThread().name}, _inputPartial=${_inputPartial}")
                    _inputPartial?.setEnabled(true)
                }
            } else {
                Log.d(TAG, "[DEBUG] agentService already running, skipping")
            }
        } catch (e: Exception) {
            Log.w(TAG, "AgentService not available", e)
            _inputPartial?.setEnabled(true)
        }
    }

    companion object {
        private const val TAG = "ChatAIPage"
    }
}
