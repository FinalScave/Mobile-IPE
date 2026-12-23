package com.qiplat.ai.android_assistant.tool

import com.rapid.api.Platform
import com.rapid.api.framework.project.ProjectDataKeys
import studio.ai.base.client.tool.P
import studio.ai.base.client.tool.Tool
import studio.ai.base.api.agent.AgentTool
import java.io.File

class WriteFileTool : AgentTool {
    companion object {
        private const val MAX_FILE_SIZE = 100 * 1024L
    }

    override fun getToolId(): String = "write_file"
    override fun getDisplayName(): String = "写入文件"

    @Tool("将内容写入项目中指定路径的文件。如果文件已存在则覆盖，不存在则创建（含父目录）。路径相对于项目根目录。")
    fun writeFile(
        @P("文件相对路径，如 src/Main.java") path: String,
        @P("要写入的完整文件内容") content: String
    ): String {
        return try {
            val project = Platform.getData(ProjectDataKeys.PROJECT)
                ?: return "无法获取当前项目"
            val projectDir = project.projectDir ?: return "无法获取项目目录"
            val file = File(projectDir, path)

            // 安全检查
            if (!file.canonicalPath.startsWith(projectDir.canonicalPath)) {
                return "不允许访问项目目录外的文件"
            }
            if (content.length > MAX_FILE_SIZE) {
                return "内容过大 (${content.length / 1024}KB)，超过100KB限制"
            }

            // 用户确认
            val desc = if (file.exists()) "覆盖写入文件" else "创建新文件"
            if (!FileModifyConfirmHelper.confirm(path, desc)) {
                return "用户取消了写入操作"
            }

            // 确保父目录存在
            file.parentFile?.mkdirs()
            file.writeText(content)
            FileModifyConfirmHelper.refreshOpenEditor(file)

            "文件已写入: $path (${content.length} 字符)"
        } catch (e: Exception) {
            "写入文件失败: ${e.localizedMessage}"
        }
    }
}
