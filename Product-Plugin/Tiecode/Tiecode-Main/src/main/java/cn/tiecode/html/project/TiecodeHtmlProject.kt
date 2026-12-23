package cn.tiecode.html.project

import cn.tiecode.api.PublicPathExt
import cn.tiecode.compiler.component.TCTargetPlatform
import cn.tiecode.foundation.project.TieLibKeys
import cn.tiecode.foundation.project.TiecodeProject
import cn.tiecode.html.project.config.DebugRunConfiguration
import cn.tiecode.html.project.task.compile.HtmlCompileWithTiecodecTask
import com.rapid.api.framework.project.ProjectServiceKeys
import java.io.File

class TiecodeHtmlProject(): TiecodeProject() {

    companion object {
        const val DEFAULT_NAMESPACE = "结绳.网页"
        const val BASE_LIB_NAME = "网页基本库"
        const val LIB_INSTALL_DIR = "Tiecode/WebPage"
        const val SDK_INSTALL_DIR = "Tiecode/WebPage"
        const val TARGET_DIR_JS = "js"
        const val TARGET_DIR_CSS = "css"
        const val CACHE_LAYOUT_DIR = "$DIR_CACHE/layout"
    }

    override fun prepare() {
        addDefaultTasks()
        addRunConfiguration(DebugRunConfiguration(this))
    }

    private fun addDefaultTasks() {
        val tools = com.rapid.api.Platform.getService(ProjectServiceKeys.TOOLCHAIN)
        val compileWithTiecodecTask =
            HtmlCompileWithTiecodecTask(
                tools
            )
        addTask(compileWithTiecodecTask)
    }

    override fun getLibInstallDir(): File {
        val libPath = com.rapid.api.Platform.getSystemPath().getPublicPath(PublicPathExt.LIBS)
        return File(libPath, LIB_INSTALL_DIR)
    }

    override fun getNamespace(): String {
        return DEFAULT_NAMESPACE
    }

    override fun getBaseLibDir(): File? {
        return getChildFile(TieLibKeys.PROJECT_LIB_DIR + File.separator + BASE_LIB_NAME)
    }

    override fun getPlatform(): TCTargetPlatform {
        return TCTargetPlatform.HTML
    }
}