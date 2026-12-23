package com.qiplat.develop.framework.domain.menu

import android.graphics.drawable.Drawable
import androidx.core.content.ContextCompat
import com.qiplat.develop.R
import com.qiplat.open.ui.widget.dialog.QiLoadingDialog
import com.rapid.api.framework.domain.menu.BaseDomainMenuAction
import com.rapid.api.framework.domain.menu.DomainMenuAction
import com.rapid.api.framework.project.ProjectDataKeys
import com.rapid.framework.data.DataHolder
import com.rapid.util.TypeUtils
import com.rapid.util.android.ContentUtils

class ProjectShareMenuAction: BaseDomainMenuAction() {
    override fun getParentId(): String  = DomainMenuAction.ID_PROJECT

    override fun getId(): String = DomainMenuAction.ID_PROJECT_SHARE

    override fun getTitle(): String = applicationContext.getString(R.string.menu_domain_project_share)

    override fun getIcon(): Drawable? = ContextCompat.getDrawable(activity, R.drawable.ic_domain_menu_share)

    override fun perform(args: DataHolder) {
        val loadingDialog = QiLoadingDialog.make(activity)
        loadingDialog.setTipText("正在创建文件中....")
        activity.runOnUiThread {
            loadingDialog.show()
        }

        Thread{
            val project = args.getData(ProjectDataKeys.PROJECT)
            args.getData(ProjectDataKeys.PROJECT_MANAGER)?.apply {
                val path = this.backup(TypeUtils.cast(project))
                ContentUtils.shareFile(activity, path)
                activity.runOnUiThread {
                    loadingDialog.dismiss()
                }
            }
        }.start()
    }
}