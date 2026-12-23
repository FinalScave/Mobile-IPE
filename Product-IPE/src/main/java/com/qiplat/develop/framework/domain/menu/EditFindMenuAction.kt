package com.qiplat.develop.framework.domain.menu

import android.graphics.drawable.Drawable
import androidx.core.content.ContextCompat
import com.qiplat.develop.R
import com.qiplat.develop.page.project.domain.Domain
import com.rapid.api.component.widget.window.Window
import com.rapid.api.framework.domain.menu.BaseDomainEditMenuAction

class EditFindMenuAction: BaseDomainEditMenuAction() {
    override fun getParentId(): String  = ID_ROOT

    override fun getId(): String = ID_EDIT_FIND

    override fun getTitle(): String = applicationContext.getString(R.string.menu_domain_edit_find)

    override fun getIcon(): Drawable? = ContextCompat.getDrawable(activity, R.drawable.ic_edit_operation_find)

    override fun perform(args: Window?) {
        val domain = activity as Domain
        domain.startFindMode()
    }
}