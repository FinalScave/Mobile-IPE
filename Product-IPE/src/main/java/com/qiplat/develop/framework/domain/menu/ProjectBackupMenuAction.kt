package com.qiplat.develop.framework.domain.menu

import android.graphics.drawable.Drawable
import android.widget.Toast
import androidx.core.content.ContextCompat
import com.qiplat.develop.R
import com.qiplat.open.ui.widget.dialog.QiLoadingDialog
import com.rapid.api.framework.domain.menu.BaseDomainMenuAction
import com.rapid.api.framework.domain.menu.DomainMenuAction
import com.rapid.api.framework.project.ProjectDataKeys
import com.rapid.framework.data.DataHolder
import com.rapid.util.TypeUtils

class ProjectBackupMenuAction: BaseDomainMenuAction() {
    override fun getParentId(): String  = DomainMenuAction.ID_PROJECT

    override fun getId(): String = DomainMenuAction.ID_PROJECT_BACKUP

    override fun getTitle(): String = applicationContext.getString(R.string.menu_domain_project_backup)

    override fun getIcon(): Drawable? = ContextCompat.getDrawable(activity, R.drawable.ic_domain_menu_backup)

    override fun perform(args: DataHolder) {
        val loadingDialog = QiLoadingDialog.make(activity)
        loadingDialog.setTipText("正在备份中....")
        activity.runOnUiThread {
            loadingDialog.show()
        }

        Thread {
            val project = args.getData(ProjectDataKeys.PROJECT)
            val projectManager = args.getData(ProjectDataKeys.PROJECT_MANAGER)
            projectManager.backup(TypeUtils.cast(project))
            activity.runOnUiThread {
                loadingDialog.dismiss()
                Toast.makeText(activity, R.string.tip_project_backup_success, Toast.LENGTH_SHORT).show()
            }
        }.start()
    }
}