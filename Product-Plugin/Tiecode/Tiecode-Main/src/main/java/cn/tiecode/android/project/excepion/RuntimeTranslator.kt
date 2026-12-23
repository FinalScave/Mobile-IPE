package cn.tiecode.android.project.excepion

import cn.tiecode.api.android.provider.ExceptionTranslator
import cn.tiecode.compiler.component.TCSourceMapping

class RuntimeTranslator : ExceptionTranslator {
    companion object {
        private const val UNABLE_START_ACTIVITY = "Unable to start activity"
        private const val CANNOT_TOAST = "Can't toast"
        private const val SET_CLICK_ADAPTER_VIEW = "setOnClickListener for an AdapterView"
    }

    override fun getTranslationName(): String {
        return "运行时异常"
    }

    override fun getTranslationMessage(message: String, maps: TCSourceMapping): String {
        if (message.contains(UNABLE_START_ACTIVITY)) {
            return processUnableStartActivity(message, maps)
        }
        if (message.contains(CANNOT_TOAST)) {
            return processCannotToast()
        }
        return if (message.contains(SET_CLICK_ADAPTER_VIEW)) {
            processAdapterViewClick()
        } else message
    }

    private fun processCannotToast(): String {
        return "不能在非主线程进行弹出提示等界面操作"
    }

    private fun processAdapterViewClick(): String {
        return "不能为适配器组件（如列表框、下拉列表框等）设置被单击事件\n\t也许你是想设置项目被单击事件写错了"
    }

    private fun processUnableStartActivity(message: String, maps: TCSourceMapping): String {
        val lbrace = message.indexOf('{')
        val rbrace = message.indexOf('}')
        var activityName = message.substring(lbrace + 1, rbrace)
        val error = message.substring(rbrace + 1)
        val index = activityName.indexOf('/')
        val pkg = activityName.substring(0, index)
        activityName = activityName.substring(index + 1)
        var olgPkg = maps.getOriginalName(pkg)
        if (olgPkg == null) {
            olgPkg = pkg
        }
        val lastDot = activityName.lastIndexOf('.')
        val activityPkg = activityName.substring(0, lastDot)
        var oldActivityPkg = maps.getOriginalName(activityPkg)
        if (oldActivityPkg == null) {
            oldActivityPkg = activityPkg
        }
        activityName = activityName.substring(lastDot + 1)
        var oldActivityName = maps.getOriginalName(activityName)
        if (oldActivityName == null) {
            oldActivityName = activityName
        }
        return "无法启动窗口: $olgPkg/$oldActivityPkg.$oldActivityName$error"
    }
}