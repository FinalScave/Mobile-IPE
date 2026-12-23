package studio.ai.base.page.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import studio.ai.base.R
import studio.ai.base.api.page.ChatMessage
import studio.ai.base.api.page.ChatMessageRole

class ChatMessageAdapter(val messages: MutableList<ChatMessage>) :
    RecyclerView.Adapter<ChatMessageViewHolder>() {

    companion object {
        const val TYPE_USER = 1
        const val TYPE_ASSISTANT = 2
        const val TYPE_TOOL = 3
        const val TYPE_SYSTEM = 4
    }

    override fun getItemViewType(position: Int): Int {
        return when (messages[position].role) {
            ChatMessageRole.USER -> TYPE_USER
            ChatMessageRole.ASSISTANT -> TYPE_ASSISTANT
            ChatMessageRole.TOOL -> TYPE_TOOL
            ChatMessageRole.SYSTEM -> TYPE_SYSTEM
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChatMessageViewHolder {
        val layoutId = when (viewType) {
            TYPE_USER -> R.layout.item_chat_message_right
            TYPE_ASSISTANT -> R.layout.item_chat_message_left
            TYPE_TOOL -> R.layout.item_chat_message_tool
            else -> R.layout.item_chat_message_tool
        }
        val view = LayoutInflater.from(parent.context).inflate(layoutId, parent, false)
        return ChatMessageViewHolder(view)
    }

    override fun getItemCount(): Int {
        return messages.size
    }

    override fun onBindViewHolder(holder: ChatMessageViewHolder, position: Int) {
        val message = messages[position]
        holder.bind(message)

        if (position == messages.lastIndex && message.role == ChatMessageRole.ASSISTANT && message.content.isEmpty()) {
            holder.printerMarkDownTextView?.startPrinting("")
            holder.showThinkingIndicator()
        }
    }

    override fun onBindViewHolder(
        holder: ChatMessageViewHolder,
        position: Int,
        payloads: MutableList<Any>
    ) {
        if (payloads.isNotEmpty() && payloads.any { it is String }) {
            val message = messages[position]

            // Tool 消息的 payload 更新
            if (message is ChatMessage.ToolMessage) {
                holder.bind(message)
                return
            }

            // 更新推理内容（流式阶段展开显示）
            if (message is ChatMessage.AssistantMessage) {
                holder.updateThinkingContent(message.thinkingContent, streaming = true)
            }

            // 更新主内容
            holder.printerMarkDownTextView?.let { view ->
                val fullContent = message.content
                if (fullContent.isEmpty()) return@let
                // 有内容到来时隐藏思考指示器
                holder.hideThinkingIndicator()
                if (view.isStarted) {
                    view.appendPrinting(fullContent, false)
                } else {
                    view.setMarkdownText(fullContent)
                }
            }
        } else {
            super.onBindViewHolder(holder, position, payloads)
        }
    }
}
