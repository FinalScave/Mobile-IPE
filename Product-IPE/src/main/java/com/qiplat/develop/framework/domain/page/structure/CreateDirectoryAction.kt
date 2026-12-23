package com.qiplat.develop.framework.domain.page.structure

import android.widget.Toast
import com.qiplat.develop.R
import com.qiplat.open.ui.widget.dialog.QiBottomDialog
import com.qiplat.open.ui.widget.input.QiTextInputField
import com.rapid.api.framework.domain.DomainServiceKeys
import com.rapid.api.framework.project.ProjectEventKeys
import com.rapid.api.project.structure.PSFile
import com.rapid.api.project.structure.PSObject
import com.rapid.api.project.structure.TreeNode
import java.io.File

class CreateDirectoryAction: FileUndoableAction() {
    private var targetNode: TreeNode<PSObject>? = null
    private var createdDirName: String? = null

    override fun undo() {
        TODO("Not yet implemented")
    }

    override fun redo() {
        createdDirName?.let {
            createDirectory(it)
        }
    }

    override fun perform(arg: TreeNode<PSObject>) {
        this.targetNode = arg
        showNewDirDialog()
    }

    private fun showNewDirDialog() {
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
            createDirectory(text)
            dialog.dismiss()
        }
    }

    private fun createDirectory(name: String) {
        val parentDir = targetNode?.source as PSFile
        val dir = parentDir.file
        val file = File(dir, name)
        if (file.mkdirs()) {
            createdDirName = name
            val psFile = PSFile(file)

            val domainPageService = getService(DomainServiceKeys.PAGE)
            val page = domainPageService.structurePage
            page.notifyAddChild(targetNode, psFile)

            framework.dispatchEvent(ProjectEventKeys.FILE) {
                it.afterCreation(parentDir.virtualFile, psFile.virtualFile)
            }
        }
    }

    private fun deleteDirectory(name: String) {
        val parentDir = targetNode?.source as PSFile
        val dir = parentDir.file
        val file = File(dir, name)
        if (file.mkdirs()) {
            createdDirName = name
            val psFile = PSFile(file)

            val domainPageService = getService(DomainServiceKeys.PAGE)
            val page = domainPageService.structurePage
            page.notifyAddChild(targetNode, psFile)

            framework.dispatchEvent(ProjectEventKeys.FILE) {
                it.afterCreation(parentDir.virtualFile, psFile.virtualFile)
            }
        }
    }
}