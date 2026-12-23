package com.rapid.android.ui.widget.tab

import android.content.Context
import android.util.AttributeSet
import com.rapid.android.ui.R
import com.qiplat.open.ui.util.ViewUtils
import com.qiplat.open.ui.widget.tab.QiTabView
import com.rapid.api.Platform
import com.rapid.api.framework.common.CommonServiceKeys
import com.rapid.api.framework.common.theme.AppTheme


class TabView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : QiTabView(context, attrs, defStyleAttr) {

    init {
        val themeProvider = Platform.getService(CommonServiceKeys.APP_THEME)
        val appTheme = themeProvider.getTheme()
        val colorPrimary: Int = appTheme.getColor(AppTheme.COLOR_PRIMARY)
        if (colorPrimary != 0) {
            indicatorView.setBackgroundColor(colorPrimary)
        }
    }

    override fun setSelectState(selected: Boolean) {
        super.setSelectState(selected)
        if (selected) {
            val themeProvider = Platform.getService(CommonServiceKeys.APP_THEME)
            val appTheme = themeProvider.theme
            var color = appTheme.getColor(AppTheme.COLOR_CONTROL_ACTIVE)
            if (color == 0) {
                color = ViewUtils.getAttributeColor(context, R.attr.TabActiveColor)
            }
            rootView.setBackgroundColor(color)
        }
    }
}