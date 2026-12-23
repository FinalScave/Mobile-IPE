package studio.androjs.project

import com.rapid.api.project.CodeProject
import studio.androjs.project.running.PackagePluginConfig
import studio.androjs.project.running.RunAsPluginConfig
import studio.androjs.project.running.RunScriptConfig
import java.io.File

class AndroJsProject : CodeProject() {
    companion object {
        const val MAIN_JS = "main.js"
        const val PLUGIN_LOCK = ".plugin"
    }

    override fun prepare() {
        super.prepare()
        if (isIPEPlugin()) {
            addRunConfiguration(RunAsPluginConfig(this))
            addRunConfiguration(PackagePluginConfig(this))
        } else {
            addRunConfiguration(RunScriptConfig())
        }
    }

    fun isIPEPlugin(): Boolean {
        return getChildFile(PLUGIN_LOCK).exists()
    }

    fun getPluginConfigFile(): File {
        return getChildFile("META-INF/program.json")
    }
}
