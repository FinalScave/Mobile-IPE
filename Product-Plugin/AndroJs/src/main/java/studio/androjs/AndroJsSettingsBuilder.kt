package studio.androjs

import com.rapid.api.component.page.setting.SettingsPage
import com.rapid.api.framework.common.setting.AsSubSettingsInfo
import com.rapid.api.framework.common.setting.BaseSettingsBuilder

class AndroJsSettingsBuilder : BaseSettingsBuilder() {
    companion object {
        const val ID = "androjs"
    }

    override fun dispose() {
    }

    override fun getParentId(): String = ID_ROOT

    override fun getId(): String = ID

    override fun getAsSubSettingsInfo(): AsSubSettingsInfo? {
        return AsSubSettingsInfo(
            "项目管理器",
            "AndroJs项目管理器",
            "设置AndroJs项目的各项配置"
        )
    }

    override fun build(settingsPage: SettingsPage) {

    }
}
