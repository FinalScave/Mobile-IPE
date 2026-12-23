package studio.ai.base.page.agent

import android.view.View
import studio.ai.base.api.page.AIPageType
import studio.ai.base.api.partial.AIInputPartial
import studio.ai.base.api.partial.AIMessagePartial
import studio.ai.base.api.partial.AIToolPartial
import studio.ai.base.page.BaseAIPage
import studio.ai.base.page.partial.ChatInputPartialImpl
import studio.ai.base.page.partial.MessagePartialImpl
import studio.ai.base.page.partial.ToolPartialImpl

class AgentAIPage : BaseAIPage() {
    @JvmField
    var _toolPartial: AIToolPartial? = null

    override fun onGetPageType(): AIPageType = AIPageType.AGENT

    override fun createMessagePartial(): AIMessagePartial = MessagePartialImpl()

    override fun createInputPartial(): AIInputPartial = ChatInputPartialImpl()

    override fun getToolPartial(): AIToolPartial? = _toolPartial

    override fun onViewCreated(rootView: View) {
        _toolPartial = ToolPartialImpl()
    }
}
