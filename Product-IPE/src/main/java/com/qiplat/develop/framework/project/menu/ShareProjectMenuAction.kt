package com.qiplat.develop.framework.project.menu

import android.graphics.drawable.Drawable
import com.qiplat.develop.R
import com.qiplat.open.ui.widget.dialog.QiLoadingDialog
import com.rapid.api.framework.project.ProjectDataKeys
import com.rapid.api.framework.project.menu.BaseProjectMenuAction
import com.rapid.api.project.Project
import com.rapid.util.TypeUtils
import com.rapid.util.android.ContentUtils
import com.rapid.util.android.ContextUtils

class ShareProjectMenuAction : BaseProjectMenuAction() {

    override fun getId(): String {
        return ID_SHARE
    }

    override fun getTitle(): String {
        return applicationContext.getString(R.string.menu_project_share)
    }

    override fun getIcon(): Drawable {
        return ContextUtils.getDrawable(
            activity,
            R.drawable.ic_domain_menu_share
        )
    }

    override fun perform(args: Project?) {
        val loadingDialog = QiLoadingDialog.make(activity)
        loadingDialog.setTipText("正在创建文件中....")
        activity.runOnUiThread {
            loadingDialog.show()
        }

        Thread {
            val project = getData(ProjectDataKeys.PROJECT)
            getData(ProjectDataKeys.PROJECT_MANAGER)?.apply {
                val path = this.backup(TypeUtils.cast(project))
                ContentUtils.shareFile(activity, path)
                activity.runOnUiThread {
                    loadingDialog.dismiss()
                }
            }
        }.start()
    }
}