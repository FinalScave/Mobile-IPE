package com.qiplat.develop.framework.project.file

import android.graphics.drawable.Drawable
import com.rapid.util.android.ContentUtils
import com.rapid.api.framework.project.file.BaseFileMenuAction
import com.rapid.api.project.structure.PSObject
import com.rapid.api.project.structure.PSFile
import com.qiplat.develop.R
import com.rapid.api.project.structure.TreeNode

class OpenFileMenuAction: BaseFileMenuAction() {

    override fun getId(): String {
        return ID_OPEN_FILE
    }

    override fun getTitle(): String {
        return applicationContext.getString(R.string.menu_file_open)
    }

    override fun getIcon(): Drawable? {
        return null
    }

    override fun perform(arg: TreeNode<PSObject>) {
        val source = arg.source as PSFile
        val file = source.file
        ContentUtils.openFileByPath(activity, file.absolutePath)
    }

    override fun isEnabled(arg: TreeNode<PSObject>): Boolean {
        return arg.source is PSFile && (arg.source as PSFile).isFile
    }
}