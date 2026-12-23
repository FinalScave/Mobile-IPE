package com.qiplat.develop.framework.domain.menu

import android.graphics.drawable.Drawable
import androidx.core.content.ContextCompat
import com.rapid.api.framework.domain.menu.BaseDomainMenuAction
import com.qiplat.develop.R
import com.qiplat.develop.page.project.domain.Domain
import com.rapid.api.framework.domain.menu.DomainMenuAction
import com.rapid.framework.data.DataHolder

class SaveMenuAction: BaseDomainMenuAction(),
    DomainMenuAction {

    override fun getId(): String = DomainMenuAction.ID_SAVE

    override fun getTitle(): String = applicationContext.getString(R.string.menu_domain_save)

    override fun getIcon(): Drawable? = ContextCompat.getDrawable(activity, R.drawable.ic_domain_menu_save)

    override fun perform(args: DataHolder?) {
        (activity as Domain).saveAll()
    }
}