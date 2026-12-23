package com.rapid.android.ui.widget.input

import android.content.Context
import android.util.AttributeSet
import com.qiplat.open.ui.widget.input.QiOptionInputField

class OptionInputField @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
): QiOptionInputField(context, attrs, defStyleAttr) {

    var key: String? = null

}