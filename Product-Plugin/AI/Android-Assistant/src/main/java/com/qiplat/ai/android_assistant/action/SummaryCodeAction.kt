package com.qiplat.ai.android_assistant.action

import android.graphics.drawable.Drawable
import android.util.Log
import androidx.core.content.ContextCompat
import com.rapid.api.Platform
import com.rapid.api.framework.domain.DomainServiceKeys
import com.rapid.api.framework.domain.menu.BaseDomainMenuAction
import com.rapid.api.framework.domain.page.DomainPageService
import com.rapid.api.project.CodeProject
import com.rapid.framework.data.DataHolder
import studio.ai.base.api.AIBaseKeys
import studio.ai.base.api.page.AIPage
import studio.ai.base.api.page.ChatMessage

class AISummaryCodeAction : BaseDomainMenuAction() {
    val ID = "id_ai_summary_code"

    override fun perform(arg: DataHolder) {
        getService<DomainPageService?>(DomainServiceKeys.PAGE)!!.openToolPage(AIPage.PAGE_ID)

        val page = getService(DomainServiceKeys.PAGE)
            .findToolPage(AIPage.PAGE_ID) as? AIPage ?: return
        val controller = page.controller
        val message = "总结当前打开的代码文件"

        // 必须通过 controller.post 延迟执行，
        // 否则在 openToolPage 创建 RecyclerView 的同一调用栈中
        // 调用 notifyDataSetChanged 会导致布局状态冲突
        controller.post {
            controller.addMessage(ChatMessage.UserMessage(message))
            controller.notifyMessageInserted(controller.messages.size - 1)

            try {
                val agentService = Platform.getService(AIBaseKeys.AGENT_SERVICE)
                if (!agentService.isRunning) {
                    controller.setInputEnabled(false)
                    agentService.chat(message, controller) {
                        controller.setInputEnabled(true)
                    }
                }
            } catch (e: Exception) {
                Log.w("AISummaryCodeAction", "AgentService not available", e)
                controller.setInputEnabled(true)
            }
        }
    }

    override fun getId(): String = ID

    override fun getTitle(): String = "AI总结"
    override fun getIcon(): Drawable? =
        ContextCompat.getDrawable(activity, studio.ai.base.R.drawable.ic_ai_auto_awesome)

    override fun isEnabled(arg: DataHolder?): Boolean = project is CodeProject
}
