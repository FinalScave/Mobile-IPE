package com.qiplat.develop.framework.project.file

import android.graphics.drawable.Drawable
import android.widget.Toast
import com.rapid.api.framework.domain.DomainServiceKeys
import com.rapid.api.framework.project.ProjectEventKeys
import com.rapid.api.framework.project.ProjectServiceKeys
import com.rapid.api.framework.project.file.BaseFileMenuAction
import com.rapid.api.project.structure.extension.PSObjectCreationOption
import com.rapid.api.project.structure.PSCheckedNewChildObject
import com.rapid.api.project.structure.PSObject
import com.rapid.api.project.structure.PSFile
import com.qiplat.develop.R
import com.qiplat.open.ui.widget.dialog.QiBottomListDialog
import com.rapid.android.ui.widget.dialog.BottomFormDialog
import com.rapid.api.project.structure.TreeNode
import com.rapid.api.project.structure.extension.PSObjectCreationForm
import com.rapid.framework.data.form.Form

class CreateFileMenuAction : BaseFileMenuAction() {

    override fun getId(): String {
        return ID_CREATE_FILE
    }

    override fun getTitle(): String {
        return applicationContext.getString(R.string.menu_file_create_file)
    }

    override fun getIcon(): Drawable? {
        return null
    }

    private var target: TreeNode<PSObject>? = null

    override fun perform(arg: TreeNode<PSObject>) {
        this.target = arg
        showNewFileDialog(arg)
    }

    override fun isEnabled(node: TreeNode<PSObject>): Boolean {
        return node.source is PSFile && node.source.isDirectory
    }

    private fun showNewFileDialog(node: TreeNode<PSObject>) {
        val parent = node.source as PSCheckedNewChildObject
        val fileTypeService = getService(ProjectServiceKeys.FILE_EXTENSION)
        val options = fileTypeService.psObjectCreationOptions
        // 如果新建文件方式大于1个，则让用户选择具体使用哪种方式创建
        if (options.size > 1) {
            val dialog = QiBottomListDialog.make(activity)
            dialog.setTitle(R.string.dialog_title_create_file_option)
            dialog.setContentItems(options, { item -> item.name }) { _, _, position, _ ->
                createFileBySpecifiedOption(parent, options[position])
                dialog.dismiss()
            }
        } else {
            val option = options[0]
            createFileBySpecifiedOption(parent, option)
        }
    }

    private fun createFileBySpecifiedOption(
        dir: PSCheckedNewChildObject,
        action: PSObjectCreationOption
    ) {
        val form = action.form ?: PSObjectCreationForm.createDefault()
        val context = activity
        val dialog = BottomFormDialog.make(context)
        dialog.setTitle(action.name)
        dialog.setForm(form)
        dialog.setPositiveButton(R.string.text_ok, object : BottomFormDialog.OnCommitListener {
            override fun onCommit(form: Form) {
                createFile(action, dir, form)
                dialog.dismiss()
            }
        })
    }

    private fun createFile(
        action: PSObjectCreationOption,
        dir: PSCheckedNewChildObject,
        form: Form,
    ) {
        // 通知文件即将创建事件
        framework.dispatchEvent(ProjectEventKeys.FILE) {
            it.beforeCreation(dir.virtualFile, form.getInput(PSObjectCreationOption.KEY_FILENAME)?.stringValue)
        }

        action.create(dir, form, object : PSObjectCreationOption.OnCreatePSObjectListener {
            override fun onSuccess(psObject: PSObject) {
                target?.let {
                    val domainPageService = getService(DomainServiceKeys.PAGE)
                    domainPageService.structurePage?.notifyAddChild(it, psObject)
                    target = null
                }
                // 通知文件创建事件
                framework.dispatchEvent(ProjectEventKeys.FILE) {
                    it.afterCreation(dir.virtualFile, psObject.virtualFile)
                }
            }

            override fun onFail(message: String) {
                Toast.makeText(activity, message, Toast.LENGTH_LONG).show()
                target = null
            }
        })
    }
}