package com.qiplat.develop.framework.domain.editor

import android.graphics.drawable.Drawable
import com.rapid.api.component.widget.editor.Editor
import com.rapid.api.framework.domain.editor.BaseEditorMenuAction
import com.qiplat.develop.R

class SelectAllMenuAction: BaseEditorMenuAction() {
    override fun getId(): String = ID_SELECT_ALL

    override fun getTitle(): String = applicationContext.getString(R.string.menu_editor_text_select_all)

    override fun getIcon(): Drawable? = null

    override fun perform(arg: Editor) {
        arg.selectAll()
    }

    override fun dismissAfterPerform(): Boolean {
        return false
    }
}