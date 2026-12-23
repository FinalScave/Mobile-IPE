package com.qiplat.develop.framework.domain.window

import android.graphics.drawable.Drawable
import com.rapid.api.component.widget.window.Window
import com.rapid.api.framework.domain.DomainDataKeys
import com.rapid.api.framework.domain.window.BaseTabMenuAction
import com.qiplat.develop.R
import com.rapid.api.Platform

class CloseCurrentTabMenuAction : BaseTabMenuAction() {
    override fun perform(arg: Window?) {
        val windowContainer = Platform.getData(DomainDataKeys.WINDOWS)
        windowContainer.removeWindow(arg)
    }

    override fun getId(): String = ID_CLOSE_CURRENT

    override fun getTitle() = Platform.getApplicationContext().getString(R.string.menu_tab_close_current)

    override fun getIcon(): Drawable? = null
}

class CloseOthersTabMenuAction : BaseTabMenuAction() {
    override fun perform(arg: Window?) {
        val windowContainer = Platform.getData(DomainDataKeys.WINDOWS)
        windowContainer.removeWindowsExclude(arg)
    }

    override fun getId(): String = ID_CLOSE_OTHERS

    override fun getTitle() = Platform.getApplicationContext().getString(R.string.menu_tab_close_others)

    override fun getIcon(): Drawable? = null
}

class CloseAllTabMenuAction : BaseTabMenuAction() {
    override fun perform(arg: Window?) {
        val windowContainer = Platform.getData(DomainDataKeys.WINDOWS)
        windowContainer.removeAllWindows()
    }

    override fun getId(): String = ID_CLOSE_ALL

    override fun getTitle() = Platform.getApplicationContext().getString(R.string.menu_tab_close_all)

    override fun getIcon(): Drawable? = null
}