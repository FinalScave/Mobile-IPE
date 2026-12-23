package com.qiplat.ai.android_assistant.tool

import com.rapid.api.Platform
import com.rapid.api.framework.project.ProjectDataKeys
import studio.ai.base.client.tool.P
import studio.ai.base.client.tool.Tool
import studio.ai.base.api.agent.AgentTool
import java.io.File

class ListFilesTool : AgentTool {
    override fun getToolId(): String = "list_files"
    override fun getDisplayName(): String = "列出目录"

    @Tool("列出项目中指定目录下的文件和子目录。路径相对于项目根目录，传空字符串表示项目根目录。")
    fun listFiles(@P("目录相对路径，如 src 或空字符串表示根目录") path: String): String {
        return try {
            val project = Platform.getData(ProjectDataKeys.PROJECT)
                ?: return "无法获取当前项目"

            val projectDir = project.projectDir ?: return "无法获取项目目录"
            val dir = if (path.isEmpty()) projectDir else File(projectDir, path)

            if (!dir.exists()) return "目录不存在: $path"
            if (!dir.isDirectory) return "不是目录: $path"

            // 安全检查
            if (!dir.canonicalPath.startsWith(projectDir.canonicalPath)) {
                return "不允许访问项目目录外的路径"
            }

            val files = dir.listFiles() ?: return "无法读取目录内容"
            val filtered = files.filter { file ->
                !file.name.startsWith(".") && file.name != "build"
            }.sortedWith(compareBy<File> { !it.isDirectory }.thenBy { it.name })

            if (filtered.isEmpty()) return "目录为空: $path"

            val sb = StringBuilder("目录: ${if (path.isEmpty()) "/" else path}\n")
            for (file in filtered) {
                val suffix = if (file.isDirectory) "/" else ""
                sb.appendLine("  ${file.name}$suffix")
            }
            sb.toString()
        } catch (e: Exception) {
            "列出目录失败: ${e.localizedMessage}"
        }
    }
}
