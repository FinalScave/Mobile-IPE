package com.qiplat.ai.android_assistant.tool

import com.rapid.api.Platform
import com.rapid.api.framework.domain.DomainDataKeys
import studio.ai.base.client.tool.Tool
import io.github.rosemoe.sora.widget.CodeEditor
import studio.ai.base.api.agent.AgentTool

class GetCurrentFileTool : AgentTool {
    override fun getToolId(): String = "get_current_file"
    override fun getDisplayName(): String = "获取当前文件"

    @Tool("获取当前编辑器中正在编辑的代码文件内容和文件名。返回文件名和代码内容。")
    fun getCurrentFile(): String {
        return try {
            val windows = Platform.getData(DomainDataKeys.WINDOWS) ?: return "当前没有打开的编辑器窗口"
            val window = windows.activeWindow ?: return "当前没有活跃的编辑器窗口"
            val view = window.view

            val fileName = window.name ?: "未知文件"

            val code = if (view is CodeEditor) {
                view.text.toString()
            } else {
                return "当前窗口不是代码编辑器"
            }

            "文件名: $fileName\n内容:\n$code"
        } catch (e: Exception) {
            "获取当前文件失败: ${e.localizedMessage}"
        }
    }
}
