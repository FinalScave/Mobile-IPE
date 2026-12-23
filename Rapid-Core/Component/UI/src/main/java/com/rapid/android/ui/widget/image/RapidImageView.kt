package com.rapid.android.ui.widget.image

import android.content.Context
import android.util.AttributeSet
import com.qiplat.open.ui.module.image.QiImageView
import com.rapid.api.graphics.icon.Icon

class RapidImageView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : QiImageView(context, attrs, defStyleAttr) {
    fun setImageIcon(icon: Icon?) {
        icon?.let {
            setImageDrawable(icon.drawable)
        }
    }
}