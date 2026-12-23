package com.rapid.android.ui.widget.dialog

import android.content.Context
import androidx.annotation.StringRes
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.rapid.android.ui.R
import com.rapid.android.ui.widget.selector.color.ColorPickerLayout
import com.qiplat.open.ui.module.button.QiButton

class ColorPickerDialog constructor(context: Context): BottomSheetDialog(context) {
    private var listener: OnColorPickListener? = null
    private val colorPicker: ColorPickerLayout
    private val confirmButton: QiButton
    private val cancelButton: QiButton

    init {
        setContentView(R.layout.dialog_color_picker)

        confirmButton = findViewById(R.id.color_ok)!!
        cancelButton = findViewById(R.id.color_cancel)!!
        colorPicker = findViewById(R.id.color_picker)!!
        colorPicker.color = -0x1
        confirmButton.setOnClickListener {
            val colorInt = colorPicker.color
            val colorHex = String.format("0X%08X", colorInt)
            val colorString = String.format("#%08X", colorInt)
            listener?.onPickColor(colorInt, colorHex, colorString)
            dismiss()
        }
        cancelButton.setOnClickListener {
            dismiss()
        }
    }

    fun setOnColorPickListener(listener: OnColorPickListener?) {
        this.listener = listener;
    }

    fun setOnColorPickListener(listener: ((colorInt: Int, colorHex: String, colorString: String) -> Unit)?) {
        this.listener = object : OnColorPickListener {
            override fun onPickColor(colorInt: Int, colorHex: String, colorString: String) {
                listener?.invoke(colorInt, colorHex, colorString)
            }
        }
    }

    fun setConfirmButtonText(text: String) {
        confirmButton.text = text
    }

    fun setConfirmButtonText(@StringRes resId: Int) {
        confirmButton.setText(resId)
    }

    fun seCancelButtonText(text: String) {
        cancelButton.text = text
    }

    fun setCancelButtonText(@StringRes resId: Int) {
        cancelButton.setText(resId)
    }

    interface OnColorPickListener {
        fun onPickColor(colorInt: Int, colorHex: String, colorString: String)
    }
}