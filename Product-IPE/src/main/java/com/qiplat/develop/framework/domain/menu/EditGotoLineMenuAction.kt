package com.qiplat.develop.framework.domain.menu

import android.graphics.drawable.Drawable
import androidx.core.content.ContextCompat
import com.qiplat.develop.R
import com.qiplat.open.ui.widget.dialog.QiBottomTextInputDialog
import com.rapid.api.component.widget.window.Editable
import com.rapid.api.component.widget.window.Window
import com.rapid.api.framework.domain.menu.BaseDomainEditMenuAction

class EditGotoLineMenuAction: BaseDomainEditMenuAction() {
    override fun getParentId(): String = ID_ROOT

    override fun getId(): String = ID_EDIT_GOTO

    override fun getTitle(): String = applicationContext.getString(R.string.menu_domain_edit_goto)

    override fun getIcon(): Drawable? = ContextCompat.getDrawable(activity, R.drawable.ic_editor_action_gotodef)

    override fun perform(window: Window?) {
        if (window == null || window !is Editable) {
            return
        }
        val dialog = QiBottomTextInputDialog.make(activity)
        dialog.setTitle(R.string.dialog_edit_goto_title)
        dialog.setInputTitle(R.string.dialog_edit_goto_message)
        dialog.setInputHint(R.string.dialog_edit_goto_hint)
        dialog.setPositiveButton(R.string.dialog_edit_goto_confirm) {
            val line: Int
            val column: Int
            val text = dialog.getText()
            val index = text.indexOf(':')
            if (index == -1) {
                line = Integer.parseInt(text.trim())
                column = 1
            } else {
                line = Integer.parseInt(text.substring(0, index).trim())
                column = Integer.parseInt(text.substring(index + 1).trim())
            }
            window.gotoPosition(line - 1, column - 1)
            dialog.dismiss()
        }
    }
}