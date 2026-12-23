package com.qiplat.develop.framework.domain.menu

import android.graphics.drawable.Drawable
import androidx.core.content.ContextCompat
import com.rapid.api.framework.domain.menu.BaseDomainMenuAction
import com.qiplat.develop.R
import com.rapid.api.framework.domain.menu.DomainMenuAction
import com.rapid.framework.data.DataHolder

class ProjectMenuAction: BaseDomainMenuAction() {
    override fun getId(): String = DomainMenuAction.ID_PROJECT

    override fun getTitle(): String = applicationContext.getString(R.string.menu_domain_project)

    override fun getIcon(): Drawable? = ContextCompat.getDrawable(activity, R.drawable.ic_domain_menu_pctrl)

    override fun perform(args: DataHolder?) {

    }
}