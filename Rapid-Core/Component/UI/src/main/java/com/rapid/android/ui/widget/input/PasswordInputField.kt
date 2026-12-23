package com.rapid.android.ui.widget.input

import android.content.Context
import android.util.AttributeSet
import com.qiplat.open.ui.widget.input.QiPasswordInputField

class PasswordInputField @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
): QiPasswordInputField(context, attrs, defStyleAttr) {

    var key: String? = null

}