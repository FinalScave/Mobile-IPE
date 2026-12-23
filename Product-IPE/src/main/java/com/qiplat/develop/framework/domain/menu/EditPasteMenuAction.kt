package com.qiplat.develop.framework.domain.menu

import android.graphics.drawable.Drawable
import android.widget.Toast
import androidx.core.content.ContextCompat
import com.qiplat.develop.R
import com.rapid.api.component.widget.window.Editable
import com.rapid.api.component.widget.window.Navigable
import com.rapid.api.component.widget.window.Window
import com.rapid.api.framework.domain.menu.BaseDomainEditMenuAction

class EditPasteMenuAction: BaseDomainEditMenuAction() {
    override fun getParentId(): String = ID_ROOT

    override fun getId(): String = ID_EDIT_PASTE

    override fun getTitle(): String = applicationContext.getString(R.string.menu_domain_edit_paste)

    override fun getIcon(): Drawable? = ContextCompat.getDrawable(activity, R.drawable.ic_edit_operation_paste)

    override fun perform(window: Window?) {
        if (window is Editable) {
            if (window is Navigable) {
                if (window.isNavigationMode) {
                    Toast.makeText(activity, R.string.tip_editor_paste_navigation, Toast.LENGTH_SHORT).show()
                } else {
                    window.pasteText()
                }
            } else {
                window.pasteText()
            }
        }
    }
}