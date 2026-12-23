package com.qiplat.develop.framework.domain.menu

import android.graphics.drawable.Drawable
import androidx.core.content.ContextCompat
import com.rapid.api.framework.domain.DomainDataKeys
import com.rapid.api.framework.domain.menu.BaseDomainMenuAction
import com.rapid.api.framework.domain.menu.DomainMenuAction
import com.qiplat.develop.R
import com.rapid.api.Platform
import com.rapid.framework.data.DataHolder

class NavigationModeMenuAction: BaseDomainMenuAction() {
    override fun getParentId(): String  = DomainMenuAction.ID_ROOT

    override fun getId(): String = DomainMenuAction.ID_NAVIGATION

    override fun getTitle(): String {
        val windowContainer = Platform.getData(DomainDataKeys.WINDOWS)
        if (windowContainer != null) {
            if (windowContainer.isNavigationMode) {
                return applicationContext.getString(R.string.menu_domain_mode_edit)
            }
        }
        return applicationContext.getString(R.string.menu_domain_mode_navigation)
    }

    override fun getIcon(): Drawable? {
        val windowContainer = Platform.getData(DomainDataKeys.WINDOWS)
        if (windowContainer != null) {
            if (windowContainer.isNavigationMode) {
                return ContextCompat.getDrawable(activity, R.drawable.ic_mode_edit)
            }
        }
        return ContextCompat.getDrawable(activity, R.drawable.ic_mode_nav)
    }

    override fun perform(args: DataHolder) {
        val windowContainer = args.getData(DomainDataKeys.WINDOWS)
        if (windowContainer.isNavigationMode) {
            windowContainer.finishNavigation()
        } else {
            windowContainer.startNavigation()
        }
    }
}