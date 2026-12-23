package com.qiplat.develop.framework.project.file

import android.graphics.drawable.Drawable
import com.rapid.api.framework.project.file.BaseFileMenuAction
import com.rapid.api.project.structure.PSObject
import com.rapid.api.project.structure.PSFile
import com.rapid.api.project.structure.TreeNode
import com.rapid.fcp.FileCopyServer

class CopyFileMenuAction: BaseFileMenuAction() {

    override fun getId(): String {
        return "copy"
    }

    override fun getTitle(): String {
        return "复制文件"
    }

    override fun getIcon(): Drawable? {
        return null
    }

    override fun perform(arg: TreeNode<PSObject>) {
        val fcpServer = FileCopyServer()
        fcpServer.notifyUnion(activity)
        val source = arg.source as PSFile
        fcpServer.putWillCopyFiles(mutableListOf(source.file))
    }

    override fun isEnabled(arg: TreeNode<PSObject>): Boolean {
        return arg.source is PSFile
    }
}