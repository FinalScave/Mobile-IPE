package cn.tiecode.android.project.excepion

import cn.tiecode.api.android.provider.ExceptionTranslator
import cn.tiecode.compiler.component.TCSourceMapping

class CalledFromWrongThreadTranslator : ExceptionTranslator {
    companion object {
        private const val KEYWORD = "Only the original thread"
    }

    override fun getTranslationName(): String {
        return "更新界面组件异常"
    }

    override fun getTranslationMessage(message: String, maps: TCSourceMapping): String {
        return if (message.contains(KEYWORD)) {
            "只有在组件的原始线程能够更新组件，安卓系统中组件一般在主线程创建，所以不能在其他线程更新组件"
        } else message
    }
}