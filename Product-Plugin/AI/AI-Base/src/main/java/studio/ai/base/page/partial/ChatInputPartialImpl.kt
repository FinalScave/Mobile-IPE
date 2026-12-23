package studio.ai.base.page.partial

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import studio.ai.base.R
import studio.ai.base.api.partial.AIInputPartial

class ChatInputPartialImpl : AIInputPartial {
    private lateinit var userInputView: EditText
    private lateinit var userSendBtn: ImageView
    private var sendListener: AIInputPartial.OnSendListener? = null

    override fun createView(context: Context, container: ViewGroup?): View {
        val view = LayoutInflater.from(context)
            .inflate(R.layout.partial_ai_chat_input, container, false)

        userInputView = view.findViewById(R.id.ai_partial_user_input)
        userSendBtn = view.findViewById(R.id.ai_partial_send_btn)

        userSendBtn.setOnClickListener {
            val message = userInputView.text.toString()
            if (message.isNotEmpty()) {
                sendListener?.onSend(message)
                userInputView.text.clear()
            }
        }

        return view
    }

    override fun getInputText(): String {
        return if (::userInputView.isInitialized) userInputView.text.toString() else ""
    }

    override fun clearInput() {
        if (::userInputView.isInitialized) {
            userInputView.text.clear()
        }
    }

    override fun setOnSendListener(listener: AIInputPartial.OnSendListener?) {
        sendListener = listener
    }

    override fun setEnabled(enabled: Boolean) {
        Log.d("ChatInput", "setEnabled($enabled)")
        if (::userSendBtn.isInitialized) {
            userSendBtn.isEnabled = enabled
            userSendBtn.alpha = if (enabled) 1.0f else 0.4f
        }
    }
}
