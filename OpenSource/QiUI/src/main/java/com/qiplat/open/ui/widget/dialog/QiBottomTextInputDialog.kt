package com.qiplat.open.ui.widget.dialog

import android.content.Context
import android.view.View
import androidx.annotation.StringRes
import com.qiplat.open.ui.R
import com.qiplat.open.ui.module.button.QiButton
import com.qiplat.open.ui.module.layout.QiLinearLayout
import com.qiplat.open.ui.module.text.QiTextView
import com.qiplat.open.ui.widget.input.QiTextInputField


/**
 * @description 底部输入对话框
 * @author Scave
 */
open class QiBottomTextInputDialog(context: Context) : BaseBottomDialog(context) {
    private lateinit var rootView: QiLinearLayout
    private lateinit var titleView: QiTextView
    private lateinit var editView: QiTextInputField
    private lateinit var contentParentLayout: QiLinearLayout
    private lateinit var positiveButton: QiButton
    private lateinit var negativeButton: QiButton
    private lateinit var extraButton: QiButton

    override fun getLayoutId(): Int {
        return R.layout.dialog_bottom_input
    }

    override fun initOnclick() {
        val window = baseDialog.window!!
        titleView = window.findViewById(R.id.dialog_title)
        editView = window.findViewById(R.id.dialog_edit)
        positiveButton = window.findViewById(R.id.dialog_button_positive)
        negativeButton = window.findViewById(R.id.dialog_button_negative)
        extraButton = window.findViewById(R.id.dialog_button_extra)
        rootView = window.findViewById(R.id.dialog_root)
        contentParentLayout = window.findViewById(R.id.dialog_content_parent)
        rootView.setOnClickListener { this.dismiss() }
        negativeButton.setOnClickListener { this.dismiss() }
    }

    override fun setCancelable(cancelable: Boolean): QiBottomTextInputDialog {
        baseDialog.setCancelable(cancelable)
        rootView.setOnClickListener { }
        return this
    }

    fun setTitle(resId: Int): QiBottomTextInputDialog {
        titleView.setText(resId)
        return this
    }

    fun setTitle(title: String): QiBottomTextInputDialog {
        titleView.text = title
        return this
    }

    fun setInputTitle(text: String): QiBottomTextInputDialog {
        editView.setTitle(text)
        return this
    }

    fun setInputTitle(resId: Int): QiBottomTextInputDialog {
        editView.setTitle(context.getString(resId))
        return this
    }

    fun setInputHint(hint: String): QiBottomTextInputDialog {
        editView.setHint(hint)
        return this
    }

    fun setInputHint(resId: Int): QiBottomTextInputDialog {
        editView.setHint(context.getString(resId))
        return this
    }

    fun setPositiveButton(
        text: String,
        listener: View.OnClickListener,
    ): QiBottomTextInputDialog {
        positiveButton.text = text
        positiveButton.setOnClickListener(listener)
        positiveButton.visibility = View.VISIBLE
        return this
    }

    fun setPositiveButton(
        @StringRes id: Int,
        listener: View.OnClickListener,
    ): QiBottomTextInputDialog {
        return this.setPositiveButton(context.getString(id), listener)
    }

    fun setNegativeButton(
        text: String,
        listener: View.OnClickListener,
    ): QiBottomTextInputDialog {
        negativeButton.text = text
        negativeButton.setOnClickListener(listener)
        negativeButton.visibility = View.VISIBLE
        return this
    }

    fun setNegativeButton(
        @StringRes id: Int,
        listener: View.OnClickListener,
    ): QiBottomTextInputDialog {
        return this.setNegativeButton(context.getString(id), listener)
    }

    fun setExtraButton(
        text: String,
        listener: View.OnClickListener,
    ): QiBottomTextInputDialog {
        extraButton.text = text
        extraButton.setOnClickListener(listener)
        extraButton.visibility = View.VISIBLE
        return this
    }

    fun setExtraButton(
        @StringRes id: Int,
        listener: View.OnClickListener,
    ): QiBottomTextInputDialog {
        return this.setExtraButton(context.getString(id), listener)
    }

    fun getText(): String {
        return editView.getText()
    }

    fun setText(text: String) {
        editView.setText(text)
    }

    companion object{
        @JvmStatic
        fun make(context: Context): QiBottomTextInputDialog {
            return QiBottomTextInputDialog(context)
        }
    }
}