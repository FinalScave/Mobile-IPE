package com.qiplat.develop.framework.project.menu

import android.graphics.drawable.Drawable
import android.widget.Toast
import com.qiplat.develop.R
import com.qiplat.open.ui.widget.dialog.QiLoadingDialog
import com.rapid.api.framework.project.ProjectDataKeys
import com.rapid.api.framework.project.menu.BaseProjectMenuAction
import com.rapid.api.project.Project
import com.rapid.util.TypeUtils
import com.rapid.util.android.ContextUtils

class BackupProjectMenuAction : BaseProjectMenuAction() {

    override fun getId(): String {
        return ID_BACKUP
    }

    override fun getTitle(): String {
        return applicationContext.getString(R.string.menu_project_backup)
    }

    override fun getIcon(): Drawable {
        return ContextUtils.getDrawable(
            activity,
            R.drawable.ic_domain_menu_backup
        )
    }

    override fun perform(args: Project?) {
        val loadingDialog = QiLoadingDialog.make(activity)
        loadingDialog.setTipText("正在备份中....")
        activity.runOnUiThread {
            loadingDialog.show()
        }

        Thread {
            val project = getData(ProjectDataKeys.PROJECT)
            getData(ProjectDataKeys.PROJECT_MANAGER)?.apply {
                this.backup(TypeUtils.cast(project))
                activity.runOnUiThread {
                    loadingDialog.dismiss()
                    Toast.makeText(activity, R.string.tip_project_backup_success, Toast.LENGTH_SHORT).show()
                }
            }
        }.start()
    }
}