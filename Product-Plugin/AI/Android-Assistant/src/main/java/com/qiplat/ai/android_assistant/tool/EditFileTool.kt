package com.qiplat.ai.android_assistant.tool

import com.rapid.api.Platform
import com.rapid.api.framework.project.ProjectDataKeys
import studio.ai.base.client.tool.P
import studio.ai.base.client.tool.Tool
import studio.ai.base.api.agent.AgentTool
import java.io.File

class EditFileTool : AgentTool {
    companion object {
        private const val MAX_FILE_SIZE = 100 * 1024L
    }

    override fun getToolId(): String = "edit_file"
    override fun getDisplayName(): String = "编辑文件"

    @Tool("在项目中指定文件里搜索并替换文本。将 oldContent 替换为 newContent。路径相对于项目根目录。")
    fun editFile(
        @P("文件相对路径，如 src/Main.java") path: String,
        @P("要被替换的原始文本（必须与文件中的内容完全匹配）") oldContent: String,
        @P("替换后的新文本") newContent: String
    ): String {
        return try {
            val project = Platform.getData(ProjectDataKeys.PROJECT)
                ?: return "无法获取当前项目"
            val projectDir = project.projectDir ?: return "无法获取项目目录"
            val file = File(projectDir, path)

            // 基本检查
            if (!file.canonicalPath.startsWith(projectDir.canonicalPath)) {
                return "不允许访问项目目录外的文件"
            }
            if (!file.exists()) return "文件不存在: $path"
            if (!file.isFile) return "不是文件: $path"
            if (file.length() > MAX_FILE_SIZE) return "文件过大，超过100KB限制"

            val originalText = file.readText()

            // 级联匹配
            val matchResult = findMatch(originalText, oldContent)
            if (matchResult == null) {
                return "未找到要替换的内容。已尝试4种匹配策略（精确匹配、行尾空白忽略、空白折叠、缩进灵活），均未找到匹配。请检查 oldContent 是否正确。"
            }

            if (matchResult.count > 1) {
                return "找到 ${matchResult.count} 处匹配（策略: ${matchResult.strategy}），为安全起见请提供更多上下文使其唯一"
            }

            // 用户确认
            if (!FileModifyConfirmHelper.confirm(path, "编辑文件")) {
                return "用户取消了编辑操作"
            }

            // 执行替换
            val newText = originalText.substring(0, matchResult.start) +
                    newContent +
                    originalText.substring(matchResult.end)
            file.writeText(newText)
            FileModifyConfirmHelper.refreshOpenEditor(file)

            if (matchResult.strategy != "精确匹配") {
                "文件已编辑: $path（通过${matchResult.strategy}匹配）"
            } else {
                "文件已编辑: $path"
            }
        } catch (e: Exception) {
            "编辑文件失败: ${e.localizedMessage}"
        }
    }

    private data class MatchResult(
        val strategy: String,
        val count: Int,
        val start: Int,
        val end: Int,
    )

    /**
     * 级联匹配：依次尝试 4 种策略，返回第一个成功的匹配。
     */
    private fun findMatch(text: String, pattern: String): MatchResult? {
        // 策略1：精确匹配
        simpleMatch(text, pattern)?.let { return it }

        // 策略2：行尾空白忽略
        lineTrimmedMatch(text, pattern)?.let { return it }

        // 策略3：空白折叠
        whitespaceNormalizedMatch(text, pattern)?.let { return it }

        // 策略4：缩进灵活
        indentFlexibleMatch(text, pattern)?.let { return it }

        return null
    }

    /**
     * 策略1：精确 String.indexOf 匹配。
     */
    private fun simpleMatch(text: String, pattern: String): MatchResult? {
        val index = text.indexOf(pattern)
        if (index < 0) return null

        val count = countOccurrences(text, pattern)
        return MatchResult("精确匹配", count, index, index + pattern.length)
    }

    /**
     * 策略2：逐行 trimEnd() 后滑窗比较。
     */
    private fun lineTrimmedMatch(text: String, pattern: String): MatchResult? {
        val textLines = text.lines()
        val patternLines = pattern.lines()
        if (patternLines.isEmpty()) return null

        val trimmedPatternLines = patternLines.map { it.trimEnd() }
        var matchCount = 0
        var firstStart = -1
        var firstEnd = -1

        for (i in 0..textLines.size - patternLines.size) {
            var matches = true
            for (j in patternLines.indices) {
                if (textLines[i + j].trimEnd() != trimmedPatternLines[j]) {
                    matches = false
                    break
                }
            }
            if (matches) {
                matchCount++
                if (firstStart < 0) {
                    firstStart = lineOffset(text, i)
                    firstEnd = lineEndOffset(text, i + patternLines.size - 1)
                }
            }
        }

        if (matchCount == 0) return null
        return MatchResult("行尾空白忽略", matchCount, firstStart, firstEnd)
    }

    /**
     * 策略3：将所有连续空白折叠为单空格后匹配，但保留原始位置。
     */
    private fun whitespaceNormalizedMatch(text: String, pattern: String): MatchResult? {
        val normalizedPattern = pattern.replace(Regex("\\s+"), " ").trim()
        if (normalizedPattern.isEmpty()) return null

        // 构建 text 的归一化映射：normalizedText 中每个字符对应原始 text 中的位置
        val mapping = mutableListOf<Int>() // mapping[normalizedIndex] = originalIndex
        val normalizedText = buildString {
            var lastWasSpace = true // 开头视为空白以跳过前导空白
            for (i in text.indices) {
                val c = text[i]
                if (c.isWhitespace()) {
                    if (!lastWasSpace) {
                        append(' ')
                        mapping.add(i)
                        lastWasSpace = true
                    }
                } else {
                    append(c)
                    mapping.add(i)
                    lastWasSpace = false
                }
            }
        }

        var matchCount = 0
        var firstOrigStart = -1
        var firstOrigEnd = -1
        var searchFrom = 0

        while (true) {
            val idx = normalizedText.indexOf(normalizedPattern, searchFrom)
            if (idx < 0) break

            matchCount++
            if (firstOrigStart < 0) {
                firstOrigStart = mapping[idx]
                val endNormIdx = idx + normalizedPattern.length - 1
                firstOrigEnd = if (endNormIdx < mapping.size) mapping[endNormIdx] + 1 else text.length
            }
            searchFrom = idx + 1
        }

        if (matchCount == 0) return null
        return MatchResult("空白折叠", matchCount, firstOrigStart, firstOrigEnd)
    }

    /**
     * 策略4：逐行 trimStart() 后滑窗比较（忽略缩进差异）。
     */
    private fun indentFlexibleMatch(text: String, pattern: String): MatchResult? {
        val textLines = text.lines()
        val patternLines = pattern.lines()
        if (patternLines.isEmpty()) return null

        val trimmedPatternLines = patternLines.map { it.trimStart() }
        var matchCount = 0
        var firstStart = -1
        var firstEnd = -1

        for (i in 0..textLines.size - patternLines.size) {
            var matches = true
            for (j in patternLines.indices) {
                if (textLines[i + j].trimStart() != trimmedPatternLines[j]) {
                    matches = false
                    break
                }
            }
            if (matches) {
                matchCount++
                if (firstStart < 0) {
                    firstStart = lineOffset(text, i)
                    firstEnd = lineEndOffset(text, i + patternLines.size - 1)
                }
            }
        }

        if (matchCount == 0) return null
        return MatchResult("缩进灵活", matchCount, firstStart, firstEnd)
    }

    /**
     * 计算 pattern 在 text 中出现的次数。
     */
    private fun countOccurrences(text: String, pattern: String): Int {
        var count = 0
        var index = 0
        while (true) {
            index = text.indexOf(pattern, index)
            if (index < 0) break
            count++
            index++
        }
        return count
    }

    /**
     * 获取第 lineIndex 行在 text 中的起始偏移量。
     */
    private fun lineOffset(text: String, lineIndex: Int): Int {
        var offset = 0
        var line = 0
        while (line < lineIndex && offset < text.length) {
            if (text[offset] == '\n') line++
            offset++
        }
        return offset
    }

    /**
     * 获取第 lineIndex 行在 text 中的结束偏移量（包含换行符）。
     */
    private fun lineEndOffset(text: String, lineIndex: Int): Int {
        var offset = 0
        var line = 0
        while (offset < text.length) {
            if (text[offset] == '\n') {
                if (line == lineIndex) return offset + 1
                line++
            }
            offset++
        }
        // 最后一行没有换行符
        return if (line == lineIndex) text.length else text.length
    }
}
