package com.qiplat.develop.framework.domain.editor

import android.graphics.drawable.Drawable
import com.rapid.api.component.widget.editor.Editor
import com.rapid.api.framework.domain.editor.BaseEditorMenuAction
import com.qiplat.develop.R

class CopyTextMenuAction: BaseEditorMenuAction() {
    override fun getId(): String = ID_COPY

    override fun getTitle(): String = applicationContext.getString(R.string.menu_editor_text_copy)

    override fun getIcon(): Drawable? = null

    override fun perform(arg: Editor) {
        arg.copyText()
    }

    override fun isEnabled(arg: Editor): Boolean {
        return true
    }
}