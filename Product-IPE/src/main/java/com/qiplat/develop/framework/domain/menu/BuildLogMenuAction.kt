package com.qiplat.develop.framework.domain.menu

import android.graphics.drawable.Drawable
import androidx.core.content.ContextCompat
import com.qiplat.develop.R
import com.qiplat.develop.page.project.domain.Domain
import com.rapid.api.framework.domain.menu.BaseDomainMenuAction
import com.rapid.framework.data.DataHolder

class BuildLogMenuAction: BaseDomainMenuAction() {
    override fun getId(): String = ID_BUILD_LOG

    override fun getTitle(): String = applicationContext.getString(R.string.title_domain_bottom_build_log)

    override fun getIcon(): Drawable? = ContextCompat.getDrawable(activity, R.drawable.ic_domain_menu_build_log)

    override fun perform(args: DataHolder?) {
        val domain = activity as Domain
        domain.openBuildLogPage()
    }
}