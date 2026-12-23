package studio.androjs.project

import com.rapid.api.framework.project.file.DefaultOpeningOption
import com.rapid.api.project.CodeProjectManager
import com.rapid.api.project.TypeDescription
import studio.androjs.R
import studio.androjs.lang.JsLanguage
import studio.androjs.lang.JsLanguageEngine
import studio.androjs.lang.JsLanguageFactory
import studio.androjs.project.file.AndroJsProjectFileManager
import studio.androjs.project.file.PluginLockConcealer
import studio.androjs.project.menu.DeactivatePluginMenuAction
import studio.androjs.project.template.DefaultJsTemplate
import studio.androjs.project.template.IPEPluginJsTemplate
import studio.androjs.util.ContextLocal
import java.io.File

class AndroJsProjectManager : CodeProjectManager<AndroJsProject>() {
    companion object {
        const val ID = "studio.androjs"
    }

    init {
        addTemplate(DefaultJsTemplate())
        addTemplate(IPEPluginJsTemplate())
        this.fileManager = AndroJsProjectFileManager()
        fileManager.enableProjectJSONFilter()
        fileManager.addPSObjectFilter(PluginLockConcealer())
        fileManager.addPSObjectOpeningOption(DefaultOpeningOption.INSTANCE, "js")
        languageManager.registerLanguageFactory(JsLanguageFactory())
        languageManager.registerEngine(JsLanguage.ID, JsLanguageEngine())

        menuRegistry.add(DeactivatePluginMenuAction())
    }

    override fun getIdentifier(): String = ID

    override fun getTypeDescription(): TypeDescription =
        TypeDescription(
            "安卓JS工程",
            TypeDescription.APPLICATION,
            ContextLocal.getDrawable(R.drawable.ic_js)
        )

    override fun newProject(): AndroJsProject {
        return AndroJsProject()
    }

    override fun isProjectDir(dir: File): Boolean {
        return File(dir, AndroJsProject.MAIN_JS).exists()
    }
}
