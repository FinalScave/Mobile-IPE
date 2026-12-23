package com.qiplat.open.ui.module.layout.tab

import android.content.Context
import android.util.AttributeSet
import com.google.android.material.tabs.TabLayout
import com.qiplat.open.ui.R

/**
 * @author haydar
 * @description TabLayout,建议带style使用
 * @date 2021/8/22
 */
class QiTabLayout @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = R.attr.tabStyle
) : TabLayout(context, attrs, defStyleAttr) {
}