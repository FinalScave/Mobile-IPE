package studio.ai.base.setting

import android.view.Gravity
import android.widget.Toast
import androidx.appcompat.widget.LinearLayoutCompat
import com.qiplat.open.ui.module.layout.QiLinearLayout
import com.qiplat.open.ui.widget.dialog.QiBottomDialog
import com.rapid.android.ui.widget.input.RapidFormView
import com.rapid.api.component.page.setting.SettingsPage
import com.rapid.api.framework.common.setting.AsSubSettingsInfo
import com.rapid.api.framework.common.setting.BaseSettingsBuilder
import com.rapid.framework.data.form.Form
import com.rapid.framework.data.form.FormInput

class AIBaseSettingsBuilder : BaseSettingsBuilder() {
    companion object {
        const val ID = "AI-Base"
    }

    override fun getParentId(): String = ID_ROOT

    override fun getId(): String = ID

    override fun getAsSubSettingsInfo(): AsSubSettingsInfo =
        AsSubSettingsInfo(
            "AI能力",
            "基本环境配置",
            "AI基本环境配置",
        )

    override fun build(settingsPage: SettingsPage) {
        val llmGroup = settingsPage.getOrAddSettingGroup("大语言模型配置")
        llmGroup.addArrowItem("API配置", "所用大语言模型的API信息") {
            startPluginPage(LLMConfigPage::class.java)
        }
        llmGroup.addArrowItem("大语言任务配置", "配置各类任务所用的大模型API") {
            startPluginPage(LLMTaskConfigPage::class.java)
        }
    }

    override fun dispose() {
    }

}