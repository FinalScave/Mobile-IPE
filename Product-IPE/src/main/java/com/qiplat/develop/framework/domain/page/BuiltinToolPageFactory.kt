package com.qiplat.develop.framework.domain.page

import com.qiplat.develop.framework.domain.page.structure.ProjectStructurePage
import com.rapid.api.component.page.side.ToolPage
import com.rapid.api.component.page.side.ToolPageFactory
import com.rapid.api.project.Project
import com.rapid.api.project.ProjectManager

class StructureToolPageFactory : ToolPageFactory {
    override fun createToolPage(project: Project?, projectManager: ProjectManager<*>?): ToolPage {
        return ProjectStructurePage()
    }
}

class DebugLogToolPageFactory : ToolPageFactory {
    override fun createToolPage(project: Project?, projectManager: ProjectManager<*>?): ToolPage {
        return AndroidDebugLogPage()
    }
}

class BuildLogToolPageFactory : ToolPageFactory {
    override fun createToolPage(project: Project?, projectManager: ProjectManager<*>?): ToolPage {
        return V1BuildLogPage()
    }
}