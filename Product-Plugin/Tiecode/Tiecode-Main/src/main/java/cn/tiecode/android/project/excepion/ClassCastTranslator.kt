package cn.tiecode.android.project.excepion

import cn.tiecode.api.android.provider.ExceptionTranslator
import cn.tiecode.compiler.component.TCSourceMapping

/**
 * 强制转换类型异常
 */
class ClassCastTranslator : ExceptionTranslator {
    companion object {
        private const val KEY = " cannot be cast to "
    }

    override fun getTranslationName(): String {
        return "强制转换类型异常"
    }

    override fun getTranslationMessage(message: String, maps: TCSourceMapping): String {
        val index = message.indexOf(KEY)
        if (index == -1) {
            return message
        }
        val type1 = message.substring(0, index)
        val type2 = message.substring(index + KEY.length)
        //第一个类型
        var lastDot = type1.lastIndexOf('.')
        val pkg1 = type1.substring(0, lastDot)
        var oldPkg1 = maps.getOriginalName(pkg1)
        if (oldPkg1 == null) {
            oldPkg1 = pkg1
        }
        val class1 = type1.substring(lastDot + 1)
        var oldClass1 = maps.getOriginalName(class1)
        if (oldClass1 == null) {
            oldClass1 = class1
        }
        //第二个类型
        lastDot = type2.lastIndexOf('.')
        val pkg2 = type2.substring(0, lastDot)
        var oldPkg2 = maps.getOriginalName(pkg2)
        if (oldPkg2 == null) {
            oldPkg2 = pkg2
        }
        val class2 = type2.substring(lastDot + 1)
        var oldClass2 = maps.getOriginalName(class2)
        if (oldClass2 == null) {
            oldClass2 = class2
        }
        return "\"$oldPkg1.$oldClass1\"无法转换为\"$oldPkg2.$oldClass2\""
    }
}