package cn.tiecode.android.project

import cn.tiecode.android.lang.java.JavaLanguageFactory
import cn.tiecode.android.project.file.WindowClassCreationOption
import cn.tiecode.android.project.template.NewDefaultTemplate
import cn.tiecode.android.project.template.OldDefaultTemplate
import cn.tiecode.android.project.template.OldMDThemeTemplate
import cn.tiecode.foundation.project.TiecodeProject
import cn.tiecode.foundation.project.TiecodeProjectManager
import com.rapid.api.project.ProjectManager
import com.rapid.api.project.TypeDescription
import java.io.File

class TiecodeAppProjectManager : TiecodeProjectManager<TiecodeAppProject>() {
    companion object {
        const val ID = "cn.tiecode.android"
        private const val TYPE = "结绳安卓工程"
        private const val BASE_LIB_VERSION = "4.5"
    }

    init {
        languageManager.registerLanguageFactory(JavaLanguageFactory())
        fileManager.addPSObjectCreationOption(WindowClassCreationOption())
        addTemplate(OldDefaultTemplate())
        addTemplate(OldMDThemeTemplate())
        addTemplate(NewDefaultTemplate())
    }

    override fun getIdentifier() = ID

    override fun getTypeDescription(): TypeDescription =
        TypeDescription(
            TYPE,
            TypeDescription.APPLICATION,
            typeIcon
        )

    override fun newProject(): TiecodeAppProject {
        return TiecodeAppProject()
    }

    override fun load(
        project: TiecodeAppProject,
        presentation: ProjectManager.LoadingPresentation
    ) {
        super.load(project, presentation)
        if (TiecodeAppProject.BASE_LIB_NAME != project.name) {
            try {
                checkInitProject(project)
            } catch (e: Exception) {
                presentation.onFailure(e)
                return
            }
        }
        presentation.onSuccess()
    }

    override fun isProjectDir(dir: File): Boolean {
        val propertyFile = File(dir, TiecodeProject.FILE_PROPERTY)
        val sourceDir = File(dir, TiecodeProject.SOURCE_DIR_NAME)
        return propertyFile.exists() || sourceDir.exists()
    }
}