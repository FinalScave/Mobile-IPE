package com.qiplat.develop.framework.project.file

import android.graphics.drawable.Drawable
import com.rapid.api.framework.project.file.BaseFileMenuAction
import com.rapid.api.project.structure.PSObject
import com.rapid.api.project.structure.PSFile
import com.rapid.api.framework.domain.DomainServiceKeys
import com.rapid.api.project.structure.TreeNode
import com.rapid.fcp.FileCopyClient

class PasteFileMenuAction: BaseFileMenuAction() {
    override fun getId(): String {
        return "paste"
    }

    override fun getTitle(): String {
        return "粘贴文件"
    }

    override fun getIcon(): Drawable? {
        return null
    }

    override fun perform(arg: TreeNode<PSObject>) {
        val dir = (arg.source as PSFile).file
        val fcpClient = FileCopyClient()
        val willCopyFiles = fcpClient.getWillCopyFiles(applicationContext)
        fcpClient.copyFilesDirect(applicationContext, willCopyFiles, dir)
        getService(DomainServiceKeys.PAGE).structurePage?.forceRefresh(arg)
    }

    override fun isEnabled(arg: TreeNode<PSObject>): Boolean {
        if (arg.source !is PSFile || !arg.source.isDirectory) {
            return false
        }
        val fcpClient = FileCopyClient()
        return fcpClient.hasWillCopyFiles()
    }
}