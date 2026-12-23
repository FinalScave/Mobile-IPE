package com.qiplat.develop.framework.domain.page

import com.rapid.api.Platform
import com.rapid.api.component.page.code.DomainPage
import com.rapid.api.component.page.code.ProjectStructurePage
import com.rapid.api.component.page.side.PageAnchor
import com.rapid.api.component.page.side.ToolPage
import com.rapid.api.component.page.side.ToolPageFactory
import com.rapid.api.ext.framework.BaseService
import com.rapid.api.framework.domain.page.DomainPageService
import com.rapid.api.project.Project
import com.rapid.api.project.ProjectManager
import com.rapid.framework.extension.Reducible

class DomainPageServiceImpl: BaseService(), DomainPageService, Reducible {

    private val toolPageFactories: MutableList<ToolPageFactory> = ArrayList()

    init {
        registerToolPageFactory(StructureToolPageFactory())
        registerToolPageFactory(BuildLogToolPageFactory())
        registerToolPageFactory(DebugLogToolPageFactory())
    }

    override fun registerToolPageFactory(factory: ToolPageFactory) {
        toolPageFactories.add(factory)
    }

    override fun getStructurePage(): ProjectStructurePage? {
        return findToolPage(ProjectStructurePage.ID_STRUCTURE) as? ProjectStructurePage
    }

    override fun openPlatformLogPage() {
        (activity as? DomainPage)?.openPlatformLogPage()
    }

    override fun openBuildLogPage() {
        (activity as? DomainPage)?.openBuildLogPage()
    }

    override fun openStructurePage() {
        (activity as? DomainPage)?.openStructurePage()
    }

    override fun findToolPage(pageId: String?): ToolPage? {
        return (activity as? DomainPage)?.findToolPage(pageId)
    }

    override fun <T : ToolPage?> findToolPage(pageClass: Class<T>?): T? {
        return (activity as? DomainPage)?.findToolPage(pageClass)
    }

    override fun openToolPage(pageId: String?) {
        (activity as? DomainPage)?.openToolPage(pageId)
    }

    override fun closeAreas() {
        (activity as? DomainPage)?.closeAreas()
    }

    override fun closeArea(anchor: PageAnchor?) {
        (activity as? DomainPage)?.closeArea(anchor)
    }

    override fun isAnyAreaOpen(): Boolean {
        val activity = Platform.getActivity()
        if (activity is DomainPage) {
            return activity.isAnyAreaOpen()
        }
        return false
    }

    override fun isAreaOpen(anchor: PageAnchor?): Boolean {
        return (activity as? DomainPage)?.isAreaOpen(anchor) == true
    }

    override fun createToolPages(
        project: Project?,
        projectManager: ProjectManager<*>?
    ): MutableList<ToolPage> {
        val result = ArrayList<ToolPage>()
        toolPageFactories.forEach {
            try {
                val toolPage = it.createToolPage(project, projectManager)
                if (toolPage != null) {
                    result.add(toolPage)
                }
            } catch (_: Throwable) {
            }
        }
        return result
    }

    override fun reduceBy(classLoader: ClassLoader?) {
        toolPageFactories.removeAll {
            it.javaClass.classLoader == classLoader
        }
    }
}