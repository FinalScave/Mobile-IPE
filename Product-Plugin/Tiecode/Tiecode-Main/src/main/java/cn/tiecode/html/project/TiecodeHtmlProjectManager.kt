package cn.tiecode.html.project

import cn.tiecode.foundation.project.TiecodeProjectManager
import cn.tiecode.html.project.file.PageClassCreationOption
import cn.tiecode.html.project.template.DefaultTemplate
import cn.tiecode.html.util.ToolChainUtils
import com.rapid.api.Platform
import com.rapid.api.framework.project.file.DefaultOpeningOption
import com.rapid.api.project.ProjectManager
import com.rapid.api.project.TypeDescription
import java.io.File

class TiecodeHtmlProjectManager: TiecodeProjectManager<TiecodeHtmlProject>() {
    companion object {
        const val ID = "cn.tiecode.html"
        private const val TYPE = "结绳网页工程"
        private const val BASE_LIB_VERSION = "1.0.0-alpha1"
    }

    init {
        fileManager.addPSObjectOpeningOption(
            DefaultOpeningOption.INSTANCE, "html", "js", "css", "prm")
        fileManager.addPSObjectCreationOption(PageClassCreationOption())
        addTemplate(DefaultTemplate())
    }

    override fun getIdentifier() = ID

    override fun getTypeDescription(): TypeDescription =
        TypeDescription(
            TYPE,
            TypeDescription.APPLICATION,
            typeIcon
        )

    override fun newProject(): TiecodeHtmlProject {
        return TiecodeHtmlProject()
    }

    override fun load(
        project: TiecodeHtmlProject,
        presentation: ProjectManager.LoadingPresentation
    ) {
        super.load(project, presentation)
        ToolChainUtils.checkToolChains(Platform.getApplicationContext())
        if (TiecodeHtmlProject.BASE_LIB_NAME != project.name) {
            try {
                checkInitProject(project)
            } catch (e: Exception) {
                presentation.onFailure(e)
                return
            }
        }
        presentation.onSuccess()
    }

    override fun isProjectDir(dir: File?): Boolean {
        return false
    }
}