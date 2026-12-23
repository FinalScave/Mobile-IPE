package com.qiplat.ai.android_assistant.tool

import com.rapid.api.Platform
import com.rapid.api.framework.project.ProjectDataKeys
import studio.ai.base.client.tool.P
import studio.ai.base.client.tool.Tool
import studio.ai.base.api.agent.AgentTool
import java.io.File

class ReadFileTool : AgentTool {
    companion object {
        private const val MAX_FILE_SIZE = 100 * 1024L // 100KB
    }

    override fun getToolId(): String = "read_file"
    override fun getDisplayName(): String = "读取文件"

    @Tool("读取项目中指定路径的文件内容。路径相对于项目根目录。")
    fun readFile(@P("文件相对路径，如 src/Main.java") path: String): String {
        return try {
            val project = Platform.getData(ProjectDataKeys.PROJECT)
                ?: return "无法获取当前项目"

            val projectDir = project.projectDir ?: return "无法获取项目目录"
            val file = File(projectDir, path)

            if (!file.exists()) return "文件不存在: $path"
            if (!file.isFile) return "不是文件: $path"
            if (file.length() > MAX_FILE_SIZE) return "文件过大 (${file.length() / 1024}KB)，超过100KB限制"

            // 安全检查：确保文件在项目目录内
            if (!file.canonicalPath.startsWith(projectDir.canonicalPath)) {
                return "不允许访问项目目录外的文件"
            }

            "文件: $path\n内容:\n${file.readText()}"
        } catch (e: Exception) {
            "读取文件失败: ${e.localizedMessage}"
        }
    }
}
