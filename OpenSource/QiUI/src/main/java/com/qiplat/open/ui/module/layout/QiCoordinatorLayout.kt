package com.qiplat.open.ui.module.layout

import android.content.Context
import android.util.AttributeSet
import androidx.coordinatorlayout.R
import androidx.coordinatorlayout.widget.CoordinatorLayout

/**
 * @author haydar
 * @description androidStudio默认layout
 * @date 2021/8/23
 */
open class QiCoordinatorLayout @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = R.attr.coordinatorLayoutStyle
) : CoordinatorLayout(context, attrs, defStyleAttr) {
}