package com.qiplat.develop.framework.project.file

import android.graphics.drawable.Drawable
import android.widget.Toast
import com.qiplat.open.ui.widget.input.QiTextInputField
import com.rapid.api.framework.domain.DomainServiceKeys
import com.rapid.api.framework.project.ProjectEventKeys
import com.rapid.api.framework.project.file.BaseFileMenuAction
import com.rapid.api.project.structure.PSObject
import com.rapid.api.project.structure.PSFile
import com.qiplat.develop.R
import com.qiplat.open.ui.widget.dialog.QiBottomDialog
import com.rapid.api.kotlin.withService
import com.rapid.api.project.structure.TreeNode
import java.io.File

class CreateDirMenuAction: BaseFileMenuAction() {

    override fun getId(): String {
        return ID_CREATE_DIR
    }

    override fun getTitle(): String {
        return applicationContext.getString(R.string.menu_file_create_dir)
    }

    override fun getIcon(): Drawable? {
        return null
    }

    override fun perform(arg: TreeNode<PSObject>) {
        showNewDirDialog(arg)
    }

    override fun isEnabled(node: TreeNode<PSObject>): Boolean {
        return node.source is PSFile && node.source.isDirectory
    }

    private fun showNewDirDialog(node: TreeNode<PSObject>) {
        val parentDir = node.source as PSFile
        val dir = parentDir.file
        val context = activity
        val dialog = QiBottomDialog.make(context).setTitle(R.string.dialog_title_create_dir)
        val inputView = QiTextInputField(context)
        inputView.setTitle(applicationContext.getString(R.string.dialog_content_create_dir))
        inputView.setHint(applicationContext.getString(R.string.dialog_hint_create_dir))
        dialog.setContentView(inputView)
        dialog.setPositiveButton(R.string.text_ok) {
            val text = inputView.getText()
            if ("" == text) {
                Toast.makeText(context, R.string.tip_file_name_empty, Toast.LENGTH_SHORT).show()
                return@setPositiveButton
            }
            // 通知文件即将创建事件
            framework.dispatchEvent(ProjectEventKeys.FILE) {
                it.beforeCreation(node.source.virtualFile, text)
            }

            val file = File(dir, text)
            if (file.mkdirs()) {
                val psFile = PSFile(file)

                // 更新界面
                withService(DomainServiceKeys.PAGE) {
                    structurePage?.notifyAddChild(node, psFile)
                }

                // 通知文件创建事件
                framework.dispatchEvent(ProjectEventKeys.FILE) {
                    it.afterCreation(node.source.virtualFile, psFile.virtualFile)
                }
            }
            dialog.dismiss()
        }
    }
}