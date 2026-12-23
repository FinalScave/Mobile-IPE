package com.qiplat.develop.framework.domain.menu

import android.graphics.drawable.Drawable
import androidx.core.content.ContextCompat
import com.qiplat.develop.R
import com.rapid.api.Platform
import com.rapid.api.framework.domain.menu.BaseDomainMenuAction
import com.rapid.api.framework.project.ProjectActionKeys
import com.rapid.api.project.preview.DefaultProjectPreview
import com.rapid.framework.data.DataHolder

class OpenNewProjectMenuAction : BaseDomainMenuAction() {
    override fun perform(arg: DataHolder?) {
        val dialog = OpenNewProjectDialog(activity)
        dialog.setTitle(R.string.menu_domain_open_project)
        dialog.setOnItemClickListener { preview, manager ->
            dialog.dismiss()
            val project = manager.newProject()
            project.projectDir = (preview as DefaultProjectPreview).projectDir
            Platform.getFramework()
                .performAction2(ProjectActionKeys.OPEN_PROJECT, project, manager)
        }
    }

    override fun getId(): String = "openNewProject"

    override fun getTitle(): String = applicationContext.getString(R.string.menu_domain_open_project)

    override fun getIcon(): Drawable? = ContextCompat.getDrawable(activity, R.drawable.ic_domain_menu_open)
}

