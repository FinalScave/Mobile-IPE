package cn.tiecode.android.project.excepion

import cn.tiecode.api.android.provider.ExceptionTranslator
import cn.tiecode.compiler.component.TCSourceMapping

/**
 * 数组索引越界异常
 */
class ArrayIndexTranslator : ExceptionTranslator {
    companion object {
        private const val INDEX = "index="
    }

    override fun getTranslationName(): String {
        return "数组索引越界异常"
    }

    override fun getTranslationMessage(message: String, maps: TCSourceMapping): String {
        return if (message.contains(INDEX)) {
            processIndex(message)
        } else message
    }

    private fun processIndex(message: String): String {
        val length = message.indexOf("length=")
        val semicolon = message.indexOf(';')
        val lengthStr = message.substring(length + 7, semicolon)
        val index = message.indexOf("index=")
        val indexStr = message.substring(index + 6)
        return "数组长度: $lengthStr, 访问索引: $indexStr"
    }
}