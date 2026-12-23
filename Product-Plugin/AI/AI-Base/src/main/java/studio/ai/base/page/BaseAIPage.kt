package studio.ai.base.page

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import com.rapid.api.component.page.side.BaseToolPage
import com.rapid.api.component.page.side.PageAnchor
import com.rapid.api.component.page.side.ToolPageMenuRegistry
import studio.ai.base.R
import studio.ai.base.api.page.AIPage
import studio.ai.base.api.page.AIPageController
import studio.ai.base.api.page.AIPageType
import studio.ai.base.api.page.ChatMessage
import studio.ai.base.api.partial.AIInputPartial
import studio.ai.base.api.partial.AIMessagePartial
import studio.ai.base.api.partial.AIToolPartial

abstract class BaseAIPage : BaseToolPage(), AIPage, AIPageController {
    @JvmField
    protected var _messagePartial: AIMessagePartial? = null
    @JvmField
    protected var _inputPartial: AIInputPartial? = null

    // ToolPage 契约
    override fun getPageId(): String = AIPage.PAGE_ID
    override fun getName(): String = "AI"
    override fun getAnchor(): PageAnchor = PageAnchor.BOTTOM_EXPANDED
    override fun getMenus(): ToolPageMenuRegistry = ToolPageMenuRegistry()

    // AIPage 契约
    override fun getController(): AIPageController = this
    override fun getPageType(): AIPageType = onGetPageType()
    override fun getMessagePartial(): AIMessagePartial? = _messagePartial
    override fun getInputPartial(): AIInputPartial? = _inputPartial
    override fun getToolPartial(): AIToolPartial? = null

    // 模板方法：子类实现
    abstract fun onGetPageType(): AIPageType
    abstract fun createMessagePartial(): AIMessagePartial
    abstract fun createInputPartial(): AIInputPartial

    override fun createView(context: Context, container: ViewGroup?): View {
        val rootView = LayoutInflater.from(context)
            .inflate(R.layout.fragment_domain_ai_page, container, false)

        // 创建 Partial 实例
        _messagePartial = createMessagePartial()
        _inputPartial = createInputPartial()

        val msgPartial = _messagePartial!!
        val inPartial = _inputPartial!!

        // 填充消息区容器
        val messageContainer = rootView.findViewById<FrameLayout>(R.id.ai_page_message_container)
        messageContainer.addView(msgPartial.createView(context, messageContainer))

        // 填充输入区容器
        val inputContainer = rootView.findViewById<FrameLayout>(R.id.ai_page_input_container)
        inputContainer.addView(inPartial.createView(context, inputContainer))

        // 注册发送回调
        inPartial.setOnSendListener(AIInputPartial.OnSendListener { message ->
            addMessage(ChatMessage.UserMessage(message))
            msgPartial.notifyItemInserted(msgPartial.messages.size - 1)
            msgPartial.scrollToBottom()
            onUserMessageSent(message)
        })

        // 子类可扩展的初始化钩子
        onViewCreated(rootView)

        return rootView
    }

    protected open fun onViewCreated(rootView: View) {}

    protected open fun onUserMessageSent(message: String) {}

    // AIPageController 编排逻辑
    override fun getMessages(): MutableList<ChatMessage> = _messagePartial!!.messages

    override fun addMessage(message: ChatMessage) {
        _messagePartial!!.addMessage(message)
    }

    override fun notifyMessagesChanged() {
        _messagePartial!!.notifyDataChanged()
    }

    override fun notifyMessagesChanged(index: Int) {
        _messagePartial!!.notifyItemChanged(index)
    }

    override fun notifyMessageInserted(index: Int) {
        _messagePartial!!.notifyItemInserted(index)
    }

    override fun removeMessage(index: Int) {
        _messagePartial!!.removeMessage(index)
    }

    override fun notifyMessageRemoved(index: Int) {
        _messagePartial!!.notifyItemRemoved(index)
    }

    override fun beginStreamResponse() {
        val msgPartial = _messagePartial ?: return
        msgPartial.post {
            addMessage(ChatMessage.AssistantMessage(""))
            msgPartial.notifyItemInserted(msgPartial.messages.size - 1)
            msgPartial.scrollToBottom()
        }
    }

    override fun appendThinkingContent(token: String) {
        val msgPartial = _messagePartial ?: return
        msgPartial.post {
            val messages = msgPartial.messages
            if (messages.isNotEmpty()) {
                val lastIndex = messages.lastIndex
                val lastMessage = messages[lastIndex]
                if (lastMessage is ChatMessage.AssistantMessage) {
                    val newThinking = lastMessage.thinkingContent + token
                    messages[lastIndex] = ChatMessage.AssistantMessage(
                        content = lastMessage.content,
                        thinkingContent = newThinking
                    )
                    msgPartial.notifyItemChanged(lastIndex, "thinking_update")
                    if (msgPartial.shouldAutoScroll()) {
                        msgPartial.scrollToBottom()
                    }
                }
            }
        }
    }

    override fun appendStreamContent(token: String) {
        val msgPartial = _messagePartial ?: return
        msgPartial.post {
            val messages = msgPartial.messages
            if (messages.isNotEmpty()) {
                val lastIndex = messages.lastIndex
                val lastMessage = messages[lastIndex]

                if (lastMessage is ChatMessage.AssistantMessage) {
                    val newContent = lastMessage.content + token
                    val newMessage = ChatMessage.AssistantMessage(
                        content = newContent,
                        thinkingContent = lastMessage.thinkingContent
                    )
                    messages[lastIndex] = newMessage
                    msgPartial.notifyItemChanged(lastIndex, token)

                    if (msgPartial.shouldAutoScroll()) {
                        msgPartial.scrollToBottom()
                    }
                }
            }
        }
    }

    override fun endStreamResponse() {
        android.util.Log.d("BaseAIPage", "[DEBUG] endStreamResponse called, thread=${Thread.currentThread().name}")
        val msgPartial = _messagePartial ?: return
        msgPartial.post {
            val messages = msgPartial.messages
            if (messages.isNotEmpty()) {
                msgPartial.notifyItemChanged(messages.lastIndex)
            }
            android.util.Log.d("BaseAIPage", "[DEBUG] endStreamResponse post executed on UI thread")
        }
    }

    override fun setInputEnabled(enabled: Boolean) {
        _inputPartial?.setEnabled(enabled)
    }

    override fun post(action: Runnable) {
        _messagePartial?.post(action)
    }
}
