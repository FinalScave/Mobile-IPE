package com.qiplat.develop.framework.project.file

import android.graphics.drawable.Drawable
import com.qiplat.develop.R
import com.rapid.api.framework.domain.DomainServiceKeys
import com.rapid.api.framework.project.ProjectEventKeys
import com.rapid.api.framework.project.file.BaseFileMenuAction
import com.rapid.api.kotlin.withService
import com.rapid.api.project.structure.PSFile
import com.rapid.api.project.structure.PSObject
import com.rapid.api.project.structure.TreeNode
import com.rapid.util.file.FileUtils
import com.rapid.util.android.SAFUtils
import java.io.File

class ImportFileMenuAction : BaseFileMenuAction() {
    override fun getId(): String {
        return ID_IMPORT_FILE
    }

    override fun getTitle(): String {
        return applicationContext.getString(R.string.menu_file_import)
    }

    override fun getIcon(): Drawable? {
        return null
    }

    override fun perform(arg: TreeNode<PSObject>) {
        this.node = arg
        openFileSelector(null) {
            handleFile(it)
        }
    }

    override fun isEnabled(node: TreeNode<PSObject>): Boolean {
        return node.source is PSFile && node.source.isDirectory
    }

    private var node: TreeNode<PSObject>? = null
    private fun handleFile(path: String?) {
        path ?: return
        node?.let {
            val psObject = it.source as PSFile

            val fileName = FileUtils.getFileName(path)
            // 通知文件创建事件
            framework.dispatchEvent(ProjectEventKeys.FILE) { event ->
                event.beforeCreation(it.source.virtualFile, fileName)
            }

            //复制文件
            val fileIn = SAFUtils.getInputForPath(activity, path)
            val copiedFile = File(psObject.file, fileName)
            val isNotifyAddChild = copiedFile.exists()
            FileUtils.copyFile(fileIn, copiedFile, true)

            if (!isNotifyAddChild) {
                //设置展开操作
                val newObject = PSFile(copiedFile)
                val suffix = FileUtils.getFileExtension(copiedFile.name)
                val fileManager = projectFramework.activeManager.fileManager
                fileManager.getPSObjectExpansionCases(suffix)?.apply {
                    newObject.extraExpansionCase = this
                }

                //更新界面
                withService(DomainServiceKeys.PAGE) {
                    structurePage?.notifyAddChild(node, newObject)
                }

                // 通知文件创建事件
                framework.dispatchEvent(ProjectEventKeys.FILE) { event ->
                    event.afterCreation(it.source.virtualFile, newObject.virtualFile)
                }
            }
        }
        node = null
    }
}