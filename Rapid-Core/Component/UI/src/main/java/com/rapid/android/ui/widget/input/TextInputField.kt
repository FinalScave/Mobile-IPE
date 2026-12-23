package com.rapid.android.ui.widget.input

import android.content.Context
import android.util.AttributeSet
import com.qiplat.open.ui.widget.input.QiTextInputField

class TextInputField @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
): QiTextInputField(context, attrs, defStyleAttr) {

    var key: String? = null

}