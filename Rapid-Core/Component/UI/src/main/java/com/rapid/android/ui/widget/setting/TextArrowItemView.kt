package com.rapid.android.ui.widget.setting

import android.content.Context
import android.util.AttributeSet
import com.qiplat.open.ui.widget.item.setting.QiTextArrowItemView
import com.rapid.api.Platform
import com.rapid.api.component.widget.item.ITextArrowItemView
import com.rapid.api.framework.common.CommonServiceKeys
import com.rapid.api.framework.common.theme.AppTheme
import com.rapid.framework.extension.SafeCommand

class TextArrowItemView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : QiTextArrowItemView(context, attrs, defStyleAttr), ITextArrowItemView {

    init {
        initViewStyles()
    }

    override fun setItemEnabled(enable: Boolean) {
        super.setItemEnabled(enable)
        val appThemeProvider = Platform.getService(CommonServiceKeys.APP_THEME)
        val appTheme = appThemeProvider.theme
        if (!enable) {
            titleView.setTextColor(appTheme.getColor(AppTheme.COLOR_TEXT_SECONDARY))
        } else {
            titleView.setTextColor(appTheme.getColor(AppTheme.COLOR_TEXT_PRIMARY))
        }
    }

    private fun initViewStyles() {
        val appThemeProvider = Platform.getService(CommonServiceKeys.APP_THEME)
        val appTheme = appThemeProvider.theme
        val itemViewSetter = appTheme.itemViewSetter
        SafeCommand.runUnstable(itemViewSetter) { setter ->
            setter.setContentView(root)
            setter.setPrimaryTextView(titleView)
            setter.setSecondaryTextView(titleSecondaryView)
            setter.setPrimaryIconView(iconView)
        }
    }
}