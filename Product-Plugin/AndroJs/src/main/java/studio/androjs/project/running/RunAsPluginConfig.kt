package studio.androjs.project.running

import android.widget.Toast
import com.rapid.api.Platform
import com.rapid.api.ext.framework.BaseObject
import com.rapid.api.project.Project
import com.rapid.api.project.component.running.RunConfiguration
import com.rapid.api.project.component.running.RunConfiguration.ResultPresentation
import com.rapid.framework.program.ProgramEngine
import com.rapid.framework.program.js.JSModel
import com.rapid.framework.program.js.JSProgram
import com.rapid.program.impl.js.JSProgramWrapper
import com.rapid.program.impl.manager.ProgramManagerImpl
import com.rapid.util.file.FileUtils
import studio.androjs.project.AndroJsProject

class RunAsPluginConfig(private val project: AndroJsProject) : BaseObject(), RunConfiguration {
    companion object {
        const val ID = "runAsPlugin"
        val runningPlugins = HashSet<JSProgramWrapper>()

        @JvmStatic
        fun getJsPlugin(project: Project?): JSProgramWrapper? {
            return runningPlugins.firstOrNull { it.descriptor.programDir == project?.projectDir }
        }

        @JvmStatic
        fun deactivateJsPlugin(project: Project?): Boolean {
            project ?: return true
            val jsProgramWrapper = getJsPlugin(project) ?: return true
            try {
                runningPlugins.remove(jsProgramWrapper)
                return jsProgramWrapper.deactivate() as? Boolean ?: false
            } catch (e: Exception) {
                Toast.makeText(Platform.getActivity(), e.message, Toast.LENGTH_SHORT).show()
                return false
            }
        }
    }

    override fun getId(): String = ID

    override fun getName(): String = "运行插件"

    override fun prepare(presentation: RunConfiguration.ReadyPresentation) {
        presentation.ready(false)
    }

    override fun run(presentation: ResultPresentation) {
        if (getJsPlugin(project) != null) {
            Toast.makeText(activity, "当前插件已在运行，请先结束运行", Toast.LENGTH_SHORT).show()
            presentation.onFailure()
            return
        }
        val programManager = ProgramManagerImpl.getInstance()
        programManager
            .getAgent<JSModel, JSProgram, JSProgramWrapper>(ProgramEngine.JS).apply {
                val model = JSModel(project.projectDir)
                model.readJSONString(FileUtils.readFile(project.getPluginConfigFile()))
                try {
                    val jsProgramWrapper = wrapProgram(programManager, model)
                    load(programManager, jsProgramWrapper)
                    jsProgramWrapper.activate()
                    Toast.makeText(activity, "插件已成功运行", Toast.LENGTH_SHORT).show()
                    runningPlugins.add(jsProgramWrapper)
                    presentation.onSuccess()
                } catch (e: Exception) {
                    e.printStackTrace()
                    Toast.makeText(activity, e.message, Toast.LENGTH_SHORT).show()
                    presentation.onFailure()
                }
            }
    }
}
