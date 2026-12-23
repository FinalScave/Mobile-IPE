package com.qiplat.develop.framework.domain.page.structure

import android.graphics.drawable.Drawable
import com.qiplat.develop.R
import com.rapid.api.Platform
import com.rapid.api.ext.framework.BaseMenuAction
import com.rapid.api.framework.domain.DomainServiceKeys
import com.rapid.framework.data.DataHolder
import com.rapid.util.android.ContextUtils

class UndoFileAction : BaseMenuAction<DataHolder>() {
    override fun perform(arg: DataHolder?) {
        val structurePage = getService(DomainServiceKeys.PAGE).structurePage
        Platform.getFramework().undoAction(structurePage)
    }

    override fun getId(): String {
        return "undo"
    }

    override fun getTitle(): String {
        return "撤销"
    }

    override fun getIcon(): Drawable {
        return ContextUtils.getDrawable(activity, R.drawable.ic_edit_operation_undo)
    }
}

class RedoFileAction : BaseMenuAction<DataHolder>() {
    override fun perform(arg: DataHolder?) {
        val structurePage = getService(DomainServiceKeys.PAGE).structurePage
        Platform.getFramework().redoAction(structurePage)
    }

    override fun getId(): String {
        return "redo"
    }

    override fun getTitle(): String {
        return "重做"
    }

    override fun getIcon(): Drawable? {
        return ContextUtils.getDrawable(activity, R.drawable.ic_edit_operation_redo)
    }
}