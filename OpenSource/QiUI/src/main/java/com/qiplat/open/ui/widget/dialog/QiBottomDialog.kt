package com.qiplat.open.ui.widget.dialog

import android.content.Context
import android.text.method.ScrollingMovementMethod
import android.view.View
import android.view.View.OnClickListener
import androidx.annotation.StringRes
import com.qiplat.open.ui.R
import com.qiplat.open.ui.module.button.QiButton
import com.qiplat.open.ui.module.layout.QiLinearLayout
import com.qiplat.open.ui.module.text.QiTextView


/**
 * @description 底部对话框
 * @author haydar
 * @date 9/27/21 3:52 PM
 */
open class QiBottomDialog(context: Context) : BaseBottomDialog(context) {

    private lateinit var rootView: QiLinearLayout
    private lateinit var titleView: QiTextView
    private lateinit var contentView: QiTextView
    private lateinit var contentParentLayout: QiLinearLayout
    private lateinit var positiveButton: QiButton
    private lateinit var negativeButton: QiButton
    private lateinit var extraButton: QiButton

    override fun getLayoutId(): Int {
        return R.layout.dialog_bottom
    }

    override fun initOnclick() {
        val window = baseDialog.window!!
        titleView = window.findViewById(R.id.dialog_title)
        contentView = window.findViewById(R.id.dialog_content)
        positiveButton = window.findViewById(R.id.dialog_button_positive)
        negativeButton = window.findViewById(R.id.dialog_button_negative)
        extraButton = window.findViewById(R.id.dialog_button_extra)
        rootView = window.findViewById(R.id.dialog_root)
        contentParentLayout = window.findViewById(R.id.dialog_content_parent)
        rootView.setOnClickListener { this.dismiss() }
        negativeButton.setOnClickListener { this.dismiss() }
    }

    override fun setCancelable(cancelable: Boolean): QiBottomDialog {
        super.setCancelable(cancelable)
        rootView.setOnClickListener { }
        return this
    }

    fun setTitle(@StringRes resId: Int): QiBottomDialog {
        titleView.setText(resId)
        return this
    }


    fun setTitle(title: String): QiBottomDialog {
        titleView.text = title
        return this
    }

    fun setContent(@StringRes resId: Int): QiBottomDialog {
        if (context.getText(resId).length > 200) contentView.movementMethod =
            ScrollingMovementMethod.getInstance()
        contentView.setText(resId)
        return this
    }

    fun setContent(content: String): QiBottomDialog {
        if (content.length > 200) contentView.movementMethod =
            ScrollingMovementMethod.getInstance()
        contentView.text = content
        return this
    }

    fun setContentView(view: View): QiBottomDialog {
        contentParentLayout.removeAllViews()
        contentParentLayout.addView(view)
        return this
    }

    fun setPositiveButton(
        text: String,
        listener: View.OnClickListener,
    ): QiBottomDialog {
        positiveButton.text = text
        positiveButton.setOnClickListener(listener)
        positiveButton.visibility = View.VISIBLE
        return this
    }

    fun setPositiveButton(
        @StringRes id: Int,
        listener: View.OnClickListener,
    ): QiBottomDialog {
        return this.setPositiveButton(context.getString(id), listener)
    }

    fun setNegativeButton(
        text: String,
        listener: View.OnClickListener,
    ): QiBottomDialog {
        negativeButton.text = text
        negativeButton.setOnClickListener(listener)
        negativeButton.visibility = View.VISIBLE
        return this
    }

    fun setNegativeButton(
        @StringRes id: Int,
        listener: View.OnClickListener,
    ): QiBottomDialog {
        return this.setNegativeButton(context.getString(id), listener)
    }

    fun setExtraButton(
        text: String,
        listener: View.OnClickListener,
    ): QiBottomDialog {
        extraButton.text = text
        extraButton.setOnClickListener(listener)
        extraButton.visibility = View.VISIBLE
        return this
    }

    fun setExtraButton(
        @StringRes id: Int,
        listener: View.OnClickListener,
    ): QiBottomDialog {
        return this.setExtraButton(context.getString(id), listener)
    }

    companion object {
        @JvmStatic
        fun make(context: Context): QiBottomDialog {
            return QiBottomDialog(context)
        }

        @JvmStatic
        fun show(context: Context, title: String, message: String) {
            QiBottomDialog(context)
                .setTitle(title)
                .setContent(message)
                .apply {
                    setPositiveButton(R.string.dialog_button_ok) {
                        dismiss()
                    }
                }
        }

        @JvmStatic
        fun show(context: Context, title: String, message: String, okText: String) {
            val dialog = QiBottomDialog(context)
            dialog.setTitle(title)
            dialog.setContent(message)
            dialog.setPositiveButton(okText) {
                dialog.dismiss()
            }
        }

        @JvmStatic
        fun show(context: Context, title: String, message: String, okText: String, okClicked: OnClickListener?) {
            val dialog = QiBottomDialog(context)
            dialog.setTitle(title)
            dialog.setContent(message)
            dialog.setPositiveButton(okText) {
                okClicked?.onClick(it)
                dialog.dismiss()
            }
        }
    }
}