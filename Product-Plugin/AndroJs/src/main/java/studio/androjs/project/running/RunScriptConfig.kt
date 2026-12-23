package studio.androjs.project.running

import android.content.Intent
import com.rapid.api.ext.framework.BaseObject
import com.rapid.api.framework.DataKeys
import com.rapid.api.project.component.running.RunConfiguration
import com.rapid.api.project.component.running.RunConfiguration.ResultPresentation
import studio.androjs.page.RunJsPage

class RunScriptConfig: BaseObject(), RunConfiguration {
    companion object {
        const val ID = "runScript"
        const val KEY_SCRIPT = "script"
    }

    override fun getId(): String = ID

    override fun getName(): String = "运行脚本"

    override fun prepare(presentation: RunConfiguration.ReadyPresentation) {
        presentation.ready(false)
    }

    override fun run(presentation: ResultPresentation) {
        presentation.onSuccess()
        getData(DataKeys.WINDOW)?.virtualFile?.let {
            startPluginPage(RunJsPage::class.java, Intent().apply {
                putExtra(KEY_SCRIPT, it.path)
            })
        }
    }
}
