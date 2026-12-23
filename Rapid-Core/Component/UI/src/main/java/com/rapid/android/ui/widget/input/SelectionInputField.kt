package com.rapid.android.ui.widget.input

import android.content.Context
import android.util.AttributeSet
import com.qiplat.open.ui.widget.input.QiSelectionInputField

class SelectionInputField @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : QiSelectionInputField(context, attrs, defStyleAttr) {

    var key: String? = null

}