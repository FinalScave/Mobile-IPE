package com.qiplat.develop.framework.project.file

import android.graphics.drawable.Drawable
import com.qiplat.develop.R
import com.qiplat.open.ui.widget.dialog.QiBottomDialog
import com.rapid.api.framework.domain.DomainServiceKeys
import com.rapid.api.framework.project.ProjectEventKeys
import com.rapid.api.framework.project.file.BaseFileMenuAction
import com.rapid.api.project.structure.PSCheckedDeleteObject
import com.rapid.api.project.structure.PSExpandableObject
import com.rapid.api.project.structure.PSObject
import com.rapid.api.project.structure.TreeNode
import com.rapid.framework.Rapid

class DeleteFileMenuAction: BaseFileMenuAction() {

    override fun getId(): String {
        return ID_DELETE_FILE
    }

    override fun getTitle(): String {
        return applicationContext.getString(R.string.menu_file_delete)
    }

    override fun getIcon(): Drawable? {
        return null
    }

    override fun perform(arg: TreeNode<PSObject>) {
        showDeleteFileDialog(arg)
    }

    private fun showDeleteFileDialog(arg: TreeNode<PSObject>){
        val dialog = QiBottomDialog.make(activity)
        dialog.setTitle(R.string.dialog_title_delete)
        dialog.setContent(R.string.dialog_content_delete)
        dialog.setPositiveButton(R.string.text_ok){
            val source = arg.source as PSCheckedDeleteObject
            val containingFiles = ArrayList<PSObject>()
            walkFiles(source, containingFiles)
            // 通知文件即将删除
            framework.dispatchEvent(ProjectEventKeys.FILE) {
                containingFiles.forEach { psObject ->
                    it.beforeDeletion(psObject.virtualFile)
                }
            }
            // 删除文件
            source.delete()

            val domainPageService = getService(DomainServiceKeys.PAGE)
            val page = domainPageService.structurePage
            page?.notifyDelete(arg)

            // 通知文件删除
            framework.dispatchEvent(ProjectEventKeys.FILE) {
                containingFiles.forEach { psObject ->
                    it.afterDeletion(psObject.virtualFile)
                }
            }

            dialog.dismiss()
        }
    }

    override fun isEnabled(node: TreeNode<PSObject>): Boolean {
        return node.source is PSCheckedDeleteObject && !node.isRoot
    }

    private fun walkFiles(file: PSObject, result: MutableList<PSObject>) {
        if (file is PSCheckedDeleteObject) {
            result.add(file)
        }
        if (file is PSExpandableObject) {
            val children = file.getChildren(null)
            children?.forEach {
                walkFiles(it, result)
            }
        }
    }
}