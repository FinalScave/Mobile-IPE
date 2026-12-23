package com.qiplat.open.ui.module.layout

import android.content.Context
import android.util.AttributeSet
import com.google.android.material.R
import com.google.android.material.appbar.CollapsingToolbarLayout

/**
 * @description 可折叠布局
 * @author haydar
 * @date 9/5/21 11:15 PM
 */
class QiCollapsingToolbarLayout @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = R.attr.collapsingToolbarLayoutStyle
) : CollapsingToolbarLayout(context, attrs, defStyleAttr) {
}