package cn.tiecode.android.project.excepion

import cn.tiecode.api.android.provider.ExceptionTranslator
import cn.tiecode.compiler.component.TCSourceMapping

/**
 * 空指针异常处理器
 */
class NullPointerTranslator : ExceptionTranslator {
    companion object {
        private const val LENGTH_OF_NULL_ARRAY = "Attempt to get length of null array"
        private const val NULL_INVOKE = "invoke virtual method"
    }

    override fun getTranslationName(): String {
        return "空指针异常"
    }

    override fun getTranslationMessage(message: String, maps: TCSourceMapping): String {
        if (message.contains(LENGTH_OF_NULL_ARRAY)) {
            return processLengthOfNullArray(message)
        }
        return if (message.contains(NULL_INVOKE)) {
            processNullInvoke(message, maps)
        } else message
    }

    private fun processLengthOfNullArray(message: String): String {
        return "获取数组长度时，所给出的数组对象为空对象"
    }

    private fun processNullInvoke(message: String, maps: TCSourceMapping): String {
        var message = message
        message = message.substring(message.indexOf('\'') + 1)
        val wsIndex = message.indexOf(' ')
        val type = message.substring(0, wsIndex)
        val methSignature = message.substring(wsIndex + 1, message.indexOf('\''))
        val paren = methSignature.lastIndexOf('(')
        val fullMethName = methSignature.substring(0, paren)
        var lastDot = fullMethName.lastIndexOf('.')
        var methName = fullMethName.substring(lastDot + 1)
        var className = fullMethName.substring(0, lastDot)
        lastDot = className.lastIndexOf('.')
        val pkg = className.substring(0, lastDot)
        className = className.substring(lastDot + 1)
        var originPkg = maps.getOriginalName(pkg)
        if (originPkg == null) {
            originPkg = pkg
        }
        var originClass = maps.getOriginalName(className)
        if (originClass == null) {
            originClass = className
        }
        className = "$originPkg.$originClass"
        if (methName.endsWith("_s")) {
            val realMethName = methName.substring(0, methName.length - 2)
            val originMeth = maps.getOriginalName(realMethName) ?: methName
            return "订阅\"$className\"中的事件\"$originMeth\"时该对象为空对象"
        } else {
            val originMeth = maps.getOriginalName(methName) ?: methName
            return "调用\"$className\"中的方法\"$originMeth\"所给出的类对象为空对象"
        }
    }
}