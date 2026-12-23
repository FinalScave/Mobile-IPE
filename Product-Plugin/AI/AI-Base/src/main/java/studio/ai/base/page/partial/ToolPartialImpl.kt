package studio.ai.base.page.partial

import android.content.Context
import android.view.View
import android.view.ViewGroup
import studio.ai.base.api.partial.AIToolPartial

class ToolPartialImpl : AIToolPartial {

    override fun createView(context: Context, container: ViewGroup?): View {
        // 预留：后续实现工具调用的可视化展示
        return View(context)
    }

    override fun showToolInvocation(toolName: String, arguments: String) {
        // 预留
    }

    override fun showToolResult(toolName: String, result: String) {
        // 预留
    }

    override fun clear() {
        // 预留
    }
}
