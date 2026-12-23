package com.qiplat.develop.framework.domain.menu

import android.graphics.drawable.Drawable
import androidx.core.content.ContextCompat
import com.qiplat.develop.R
import com.rapid.api.component.widget.window.Editable
import com.rapid.api.component.widget.window.Window
import com.rapid.api.framework.domain.menu.BaseDomainEditMenuAction

class EditDeleteLineMenuAction: BaseDomainEditMenuAction() {
    override fun getParentId(): String = ID_ROOT

    override fun getId(): String = ID_EDIT_DELETE

    override fun getTitle(): String = applicationContext.getString(R.string.menu_domain_edit_delete_line)

    override fun getIcon(): Drawable? = ContextCompat.getDrawable(activity, R.drawable.ic_edit_operation_delete)

    override fun perform(window: Window?) {
        if (window != null && window is Editable) {
            window.deleteLine()
        }
    }
}