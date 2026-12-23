package studio.ai.base.page

import android.util.Log
import com.rapid.api.component.page.side.ToolPage
import com.rapid.api.component.page.side.ToolPageFactory
import com.rapid.api.project.CodeProject
import com.rapid.api.project.Project
import com.rapid.api.project.ProjectManager
import studio.ai.base.page.chat.ChatAIPage

class AIPageFactory : ToolPageFactory {
    override fun createToolPage(project: Project, projectManager: ProjectManager<*>): ToolPage? {
        if (project !is CodeProject) {
            Log.i("AIPageFactory", "Project `" + project.name + "` is not CodeProject")
            return null
        }
        return ChatAIPage()
    }
}
