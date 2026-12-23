package com.qiplat.develop.framework.domain.editor

import android.graphics.drawable.Drawable
import com.rapid.api.component.widget.editor.Editor
import com.rapid.api.framework.domain.editor.BaseEditorMenuAction
import com.qiplat.develop.R

class CutTextMenuAction: BaseEditorMenuAction() {
    override fun getId(): String = ID_CUT

    override fun getTitle(): String = applicationContext.getString(R.string.menu_editor_text_cut)

    override fun getIcon(): Drawable? = null

    override fun perform(arg: Editor) {
        arg.cutText()
    }

    override fun isEnabled(editor: Editor?): Boolean {
        return true
    }
}