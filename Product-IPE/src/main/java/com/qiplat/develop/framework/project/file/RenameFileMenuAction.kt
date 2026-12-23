package com.qiplat.develop.framework.project.file

import android.graphics.drawable.Drawable
import android.text.TextUtils
import android.util.ArrayMap
import android.widget.Toast
import com.qiplat.develop.R
import com.qiplat.open.ui.widget.dialog.QiBottomDialog
import com.qiplat.open.ui.widget.input.QiTextInputField
import com.rapid.api.framework.domain.DomainServiceKeys
import com.rapid.api.framework.project.ProjectEventKeys
import com.rapid.api.framework.project.file.BaseFileMenuAction
import com.rapid.api.project.structure.PSCheckedRenameObject
import com.rapid.api.project.structure.PSExpandableObject
import com.rapid.api.project.structure.PSObject
import com.rapid.api.project.structure.TreeNode
import com.rapid.framework.annotation.Desc
import com.rapid.util.android.SoftKeyboardUtils
import com.rapid.util.file.FileUtils

class RenameFileMenuAction : BaseFileMenuAction() {

    override fun getId(): String {
        return ID_RENAME_FILE
    }

    override fun getTitle(): String {
        return applicationContext.getString(R.string.menu_file_rename)
    }

    override fun getIcon(): Drawable? {
        return null
    }

    override fun perform(arg: TreeNode<PSObject>) {
        showRenameDialog(arg)
    }

    override fun isEnabled(arg: TreeNode<PSObject>): Boolean {
        return arg.source is PSCheckedRenameObject && !arg.isRoot
    }

    private fun showRenameDialog(arg: TreeNode<PSObject>) {
        val renameObject = arg.source as PSCheckedRenameObject
        val activity = activity
        val dialog = QiBottomDialog.make(activity).setTitle(R.string.dialog_title_rename)
        val inputView = QiTextInputField(activity)
        inputView.setTitle(R.string.dialog_content_rename)
        inputView.setHint(R.string.dialog_hint_rename)
        inputView.setText(renameObject.name)
        inputView.selectAll()
        dialog.setContentView(inputView)
        dialog.setPositiveButton(R.string.text_ok) {
            val text = inputView.getText()
            if (TextUtils.isEmpty(text)) {
                Toast.makeText(activity, R.string.tip_file_name_empty, Toast.LENGTH_SHORT).show()
                return@setPositiveButton
            }
            // 重命名
            if (renameObject.isDirectory) {
                renameDirectory(renameObject, text)
            } else {
                renameSingleFile(renameObject, text)
            }
            // 更新数据
            val domainPageService = getService(DomainServiceKeys.PAGE)
            val page = domainPageService.structurePage
            val parent = arg.parent
            if (parent != null) {
                page?.forceRefresh(parent)
            } else {
                page?.updateData()
            }
            dialog.dismiss()
        }
        inputView.requestFocus()
        inputView.getEditView().selectAll()
        SoftKeyboardUtils.showInputMethod(activity)
    }

    private fun renameDirectory(psObject: PSCheckedRenameObject, newName: String) {
        val oldChildren = ArrayMap<String, PSObject>()
        // 重命名前递归扫描所有子文件
        scanChildrenRecursively(psObject, psObject, oldChildren)
        try {
            oldChildren.values.forEach { target ->
                framework.dispatchEvent(ProjectEventKeys.FILE) {
                    it.beforeRenaming(target.virtualFile)
                }
            }

            psObject.rename(newName)
            val newChildren = ArrayMap<String, PSObject>()
            scanChildrenRecursively(psObject, psObject, newChildren)

            // 将前后递归扫描的结果逐一通知重命名
            oldChildren.entries.forEach { entry ->
                val newObject = newChildren[entry.key] ?: return

                val oldVirtualFile = entry.value.virtualFile
                val newVirtualFile = newObject.virtualFile

                framework.dispatchEvent(ProjectEventKeys.FILE) {
                    it.afterRenaming(oldVirtualFile, newVirtualFile)
                }
            }
        } catch (_: Exception) { }
    }

    private fun scanChildrenRecursively(
        renameRoot: PSObject,
        psObject: PSObject,
        result: MutableMap<@Desc("Relative path to rename root PSObject")String, PSObject>
    ) {
        if (psObject.isDirectory && psObject is PSExpandableObject) {
            val children = psObject.getChildren(null)
            for (child in children) {
                scanChildrenRecursively(renameRoot, child, result)
            }
        } else {
            if (psObject !is PSCheckedRenameObject) {
                return
            }
            try {
                val path = psObject.virtualFile.getPath()
                val rootPath = renameRoot.virtualFile.getPath()
                val relativePath = FileUtils.relativePath(rootPath, path)
                result[relativePath] = psObject
            } catch (_: Exception) { }
        }
    }

    private fun renameSingleFile(psObject: PSCheckedRenameObject, newName: String) {
        try {
            val oldVirtualFile = psObject.virtualFile
            framework.dispatchEvent(ProjectEventKeys.FILE) {
                it.beforeRenaming(oldVirtualFile)
            }

            psObject.rename(newName)
            val newVirtualFile = psObject.virtualFile

            framework.dispatchEvent(ProjectEventKeys.FILE) {
                it.afterRenaming(oldVirtualFile, newVirtualFile)
            }
        } catch (e: Exception) {
            Toast.makeText(activity, R.string.tip_file_rename_fail, Toast.LENGTH_SHORT).show()
        }
    }
}