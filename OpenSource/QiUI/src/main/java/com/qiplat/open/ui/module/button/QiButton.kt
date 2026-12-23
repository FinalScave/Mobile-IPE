package com.qiplat.open.ui.module.button

import android.content.Context
import android.util.AttributeSet
import com.google.android.material.button.MaterialButton
import com.qiplat.open.ui.R

/**
 * @author haydar
 * @description 标准按钮
 * @date 2021/8/21
 */
class QiButton @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = R.attr.buttonStyle
) : MaterialButton(context, attrs, defStyleAttr) {
}