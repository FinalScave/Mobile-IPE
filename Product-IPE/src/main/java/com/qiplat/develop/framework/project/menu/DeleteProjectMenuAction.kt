package com.qiplat.develop.framework.project.menu

import android.graphics.drawable.Drawable
import com.qiplat.develop.R
import com.rapid.api.framework.project.menu.BaseProjectMenuAction
import com.rapid.api.project.Project
import com.rapid.util.TypeUtils
import com.rapid.util.android.ContextUtils

class DeleteProjectMenuAction : BaseProjectMenuAction() {

    override fun getId(): String {
        return ID_DELETE
    }

    override fun getTitle(): String {
        return applicationContext.getString(R.string.menu_project_delete)
    }

    override fun getIcon(): Drawable {
        return ContextUtils.getDrawable(
            activity,
            R.drawable.ic_domain_menu_delete
        )
    }

    override fun perform(project: Project?) {
        projectFramework.getManager(project)?.delete(TypeUtils.cast(project))
    }
}