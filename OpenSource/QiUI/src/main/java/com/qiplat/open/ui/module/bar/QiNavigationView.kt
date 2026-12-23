package com.qiplat.open.ui.module.bar

import android.content.Context
import android.util.AttributeSet
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.qiplat.open.ui.R

/**
 * @author haydar
 * @description 底部栏
 * @date 2021/8/22
 */
open class QiNavigationView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = R.attr.navigationViewStyle
): BottomNavigationView(context, attrs, defStyleAttr) {
}