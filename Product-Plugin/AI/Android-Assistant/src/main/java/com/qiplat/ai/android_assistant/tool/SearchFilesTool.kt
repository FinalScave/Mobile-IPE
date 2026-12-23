package com.qiplat.ai.android_assistant.tool

import com.rapid.api.Platform
import com.rapid.api.framework.project.ProjectDataKeys
import studio.ai.base.client.tool.P
import studio.ai.base.client.tool.Tool
import studio.ai.base.api.agent.AgentTool
import java.io.File

class SearchFilesTool : AgentTool {
    companion object {
        private const val MAX_RESULTS = 20
    }

    override fun getToolId(): String = "search_files"
    override fun getDisplayName(): String = "搜索文件"

    @Tool("按名称关键字在项目中递归搜索文件，返回匹配的文件路径列表（最多20条）。")
    fun searchFiles(@P("文件名关键字，如 Main 或 .java") pattern: String): String {
        return try {
            val project = Platform.getData(ProjectDataKeys.PROJECT)
                ?: return "无法获取当前项目"

            val projectDir = project.projectDir ?: return "无法获取项目目录"
            val results = mutableListOf<String>()
            val lowerPattern = pattern.lowercase()

            searchRecursive(projectDir, projectDir, lowerPattern, results)

            if (results.isEmpty()) return "未找到匹配 \"$pattern\" 的文件"

            val sb = StringBuilder("搜索 \"$pattern\" 结果 (${results.size}条):\n")
            for (path in results) {
                sb.appendLine("  $path")
            }
            sb.toString()
        } catch (e: Exception) {
            "搜索文件失败: ${e.localizedMessage}"
        }
    }

    private fun searchRecursive(
        root: File,
        dir: File,
        pattern: String,
        results: MutableList<String>
    ) {
        if (results.size >= MAX_RESULTS) return

        val files = dir.listFiles() ?: return
        for (file in files) {
            if (results.size >= MAX_RESULTS) return

            // 跳过隐藏目录和 build 目录
            if (file.name.startsWith(".") || file.name == "build") continue

            if (file.isDirectory) {
                searchRecursive(root, file, pattern, results)
            } else if (file.name.lowercase().contains(pattern)) {
                val relativePath = file.relativeTo(root).path
                results.add(relativePath)
            }
        }
    }
}
