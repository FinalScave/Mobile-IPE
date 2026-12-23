package studio.ai.base.page.adapter

import android.animation.ObjectAnimator
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.fluid.afm.markdown.widget.PrinterMarkDownTextView
import com.fluid.afm.styles.MarkdownStyles
import studio.ai.base.R
import studio.ai.base.api.page.ChatMessage
import studio.ai.base.api.page.ChatMessageRole
import studio.ai.base.api.page.ToolStatus

class ChatMessageViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
    val printerMarkDownTextView: PrinterMarkDownTextView? =
        itemView.findViewById<View>(R.id.chat_item_content) as? PrinterMarkDownTextView

    val thinkingIndicatorView: TextView? =
        itemView.findViewById(R.id.chat_item_thinking_indicator)
    val thinkingSection: View? =
        itemView.findViewById(R.id.chat_item_thinking_section)
    val thinkingHeader: View? =
        itemView.findViewById(R.id.chat_item_thinking_header)
    val thinkingArrow: ImageView? =
        itemView.findViewById(R.id.chat_item_thinking_arrow)
    val thinkingTitle: TextView? =
        itemView.findViewById(R.id.chat_item_thinking_title)
    val thinkingBody: TextView? =
        itemView.findViewById(R.id.chat_item_thinking_body)

    private var thinkingAnimator: ObjectAnimator? = null
    private var isThinkingExpanded = false

    init {
        thinkingHeader?.setOnClickListener {
            isThinkingExpanded = !isThinkingExpanded
            thinkingBody?.visibility = if (isThinkingExpanded) View.VISIBLE else View.GONE
            thinkingArrow?.animate()?.rotation(if (isThinkingExpanded) 180f else 0f)?.setDuration(200)?.start()
        }
    }

    fun bind(message: ChatMessage) {
        // Tool 类型消息的布局中 chat_item_content 是 QiTextView 而非 PrinterMarkDownTextView
        if (message is ChatMessage.ToolMessage) {
            val textView = itemView.findViewById<TextView>(R.id.chat_item_content)
            val prefix = when (message.status) {
                ToolStatus.INVOKING -> "\u23F3 "
                ToolStatus.COMPLETED -> "\u2705 "
                ToolStatus.FAILED -> "\u274C "
            }
            textView?.text = "$prefix${message.content}"
            return
        }

        printerMarkDownTextView?.let { view ->
            val styles = MarkdownStyles.getDefaultStyles()
            if (!view.isInitialized()) {
                view.init(styles, null)
            }

            if (view.isStarted) {
                view.stopPrinting("")
            }

            view.setMarkdownText(message.content)

            if (message.role == ChatMessageRole.USER) {
                view.setTextColor(view.context.getColor(R.color.user_bubble_text))
            }
        }

        // 绑定推理内容
        if (message is ChatMessage.AssistantMessage) {
            updateThinkingContent(message.thinkingContent)
        }
    }

    fun append(token: String) {
        printerMarkDownTextView?.let { view ->
            if (view.isStarted) {
                view.appendPrinting(token)
            }
        }
    }

    fun showThinkingIndicator() {
        thinkingIndicatorView?.visibility = View.VISIBLE
        thinkingAnimator = ObjectAnimator.ofFloat(thinkingIndicatorView, "alpha", 1f, 0.3f).apply {
            duration = 800
            repeatMode = ObjectAnimator.REVERSE
            repeatCount = ObjectAnimator.INFINITE
            start()
        }
    }

    fun hideThinkingIndicator() {
        thinkingAnimator?.cancel()
        thinkingIndicatorView?.visibility = View.GONE
    }

    fun updateThinkingContent(thinkingContent: String, streaming: Boolean = false) {
        if (thinkingContent.isEmpty()) {
            thinkingSection?.visibility = View.GONE
            return
        }
        thinkingSection?.visibility = View.VISIBLE
        thinkingBody?.text = thinkingContent
        thinkingTitle?.text = if (streaming) "正在深度思考..." else "已深度思考"
        // 流式阶段展开，完成后自动折叠
        setThinkingExpanded(streaming)
    }

    private fun setThinkingExpanded(expanded: Boolean) {
        isThinkingExpanded = expanded
        thinkingBody?.visibility = if (expanded) View.VISIBLE else View.GONE
        thinkingArrow?.rotation = if (expanded) 180f else 0f
    }
}
