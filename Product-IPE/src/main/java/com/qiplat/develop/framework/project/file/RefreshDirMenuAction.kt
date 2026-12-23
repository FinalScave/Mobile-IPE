package com.qiplat.develop.framework.project.file

import android.graphics.drawable.Drawable
import com.rapid.api.framework.domain.DomainServiceKeys
import com.rapid.api.framework.project.file.BaseFileMenuAction
import com.rapid.api.project.structure.PSObject
import com.rapid.api.project.structure.PSFile
import com.qiplat.develop.R
import com.rapid.api.project.structure.TreeNode

class RefreshDirMenuAction: BaseFileMenuAction(){

    override fun getId(): String {
        return ID_REFRESH_DIR
    }

    override fun getTitle(): String {
        return applicationContext.getString(R.string.menu_file_refresh_dir)
    }

    override fun getIcon(): Drawable? {
        return null
    }

    override fun perform(arg: TreeNode<PSObject>) {
        val provider = getService(DomainServiceKeys.PAGE)
        val page = provider.structurePage
        page.forceRefresh(arg)
    }

    override fun isEnabled(node: TreeNode<PSObject>): Boolean {
        return node.source is PSFile && node.source.isDirectory
    }
}