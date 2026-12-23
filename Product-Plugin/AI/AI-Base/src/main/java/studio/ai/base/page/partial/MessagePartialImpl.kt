package studio.ai.base.page.partial

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.fluid.afm.AFMInitializer
import studio.ai.base.R
import studio.ai.base.api.page.ChatMessage
import studio.ai.base.api.partial.AIMessagePartial
import studio.ai.base.page.adapter.ChatMessageAdapter

class MessagePartialImpl : AIMessagePartial {
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: ChatMessageAdapter
    private lateinit var layoutManager: LinearLayoutManager

    private var isUserInteracting = false
    private var _shouldAutoScroll = true

    override fun createView(context: Context, container: ViewGroup?): View {
        try {
            AFMInitializer.init(context, null, null, null)
        } catch (e: Exception) {
            e.printStackTrace()
        }

        val view = LayoutInflater.from(context)
            .inflate(R.layout.partial_ai_message, container, false)

        recyclerView = view.findViewById(R.id.ai_partial_message_list)
        recyclerView.itemAnimator = null

        adapter = ChatMessageAdapter(mutableListOf(ChatMessage.AssistantMessage("你好，有什么可以帮到你的？")))
        recyclerView.adapter = adapter

        layoutManager = LinearLayoutManager(context)
        layoutManager.stackFromEnd = true
        recyclerView.layoutManager = layoutManager

        recyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                super.onScrollStateChanged(recyclerView, newState)
                if (newState == RecyclerView.SCROLL_STATE_DRAGGING) {
                    isUserInteracting = true
                } else if (newState == RecyclerView.SCROLL_STATE_IDLE) {
                    isUserInteracting = false
                }
            }

            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                if (!isUserInteracting) {
                    val lastVisiblePosition =
                        layoutManager.findLastCompletelyVisibleItemPosition()
                    val itemCount = layoutManager.itemCount
                    _shouldAutoScroll = lastVisiblePosition >= itemCount - 2
                }
            }
        })

        return view
    }

    override fun getMessages(): MutableList<ChatMessage> = adapter.messages

    override fun addMessage(message: ChatMessage) {
        adapter.messages.add(message)
    }

    override fun notifyDataChanged() {
        adapter.notifyDataSetChanged()
    }

    override fun notifyItemChanged(index: Int) {
        adapter.notifyItemChanged(index)
    }

    override fun notifyItemInserted(index: Int) {
        adapter.notifyItemInserted(index)
    }

    override fun removeMessage(index: Int) {
        adapter.messages.removeAt(index)
    }

    override fun notifyItemRemoved(index: Int) {
        adapter.notifyItemRemoved(index)
    }

    override fun notifyItemChanged(index: Int, payload: Any) {
        adapter.notifyItemChanged(index, payload)
    }

    override fun scrollToBottom() {
        if (adapter.messages.isNotEmpty()) {
            recyclerView.scrollToPosition(adapter.messages.size - 1)
        }
    }

    override fun shouldAutoScroll(): Boolean = _shouldAutoScroll

    override fun post(action: Runnable) {
        if (::recyclerView.isInitialized) {
            recyclerView.post(action)
        }
    }
}
