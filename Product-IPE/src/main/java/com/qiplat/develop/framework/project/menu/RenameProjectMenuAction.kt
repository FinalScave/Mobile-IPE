package com.qiplat.develop.framework.project.menu

import android.graphics.drawable.Drawable
import android.widget.Toast
import com.qiplat.develop.R
import com.rapid.api.framework.common.CommonDataKeys
import com.rapid.api.framework.project.menu.BaseProjectMenuAction
import com.rapid.api.project.Project
import com.rapid.util.android.ContextUtils

class RenameProjectMenuAction : BaseProjectMenuAction() {
    override fun getId(): String {
        return ID_RENAME
    }

    override fun getTitle(): String {
        return applicationContext.getString(R.string.menu_project_rename)
    }

    override fun getIcon(): Drawable {
        return ContextUtils.getDrawable(
            activity,
            R.drawable.ic_domain_menu_logcat
        )
    }

    override fun perform(args: Project?) {
        val activity = getData(CommonDataKeys.ACTIVITY)
        Toast.makeText(activity, R.string.tip_project_rename_success, Toast.LENGTH_SHORT).show()
    }
}