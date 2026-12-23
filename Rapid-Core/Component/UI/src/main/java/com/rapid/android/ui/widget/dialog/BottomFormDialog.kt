package com.rapid.android.ui.widget.dialog

import android.content.Context
import android.view.View
import android.widget.Toast
import androidx.annotation.StringRes
import com.qiplat.open.ui.module.button.QiButton
import com.qiplat.open.ui.module.layout.QiLinearLayout
import com.qiplat.open.ui.module.text.QiTextView
import com.qiplat.open.ui.widget.dialog.BaseBottomDialog
import com.rapid.android.ui.R
import com.rapid.android.ui.widget.input.RapidFormView
import com.rapid.android.ui.widget.input.RapidFormView.OnCollectFormInputListener
import com.rapid.framework.data.form.Form


/**
 * @description 底部表单输入对话框
 * @author Scave
 */
open class BottomFormDialog(context: Context) : BaseBottomDialog(context) {
    private lateinit var rootView: QiLinearLayout
    private lateinit var titleView: QiTextView
    private lateinit var inputArea: RapidFormView
    private lateinit var positiveButton: QiButton
    private lateinit var negativeButton: QiButton
    private lateinit var extraButton: QiButton
    private lateinit var form: Form
    private var onCancelListener: OnCancelListener? = null

    override fun getLayoutId(): Int {
        return R.layout.dialog_bottom_form
    }

    override fun initOnclick() {
        val window = baseDialog.window!!
        titleView = window.findViewById(R.id.dialog_title)
        inputArea = window.findViewById(R.id.dialog_input_area)
        positiveButton = window.findViewById(R.id.dialog_button_positive)
        negativeButton = window.findViewById(R.id.dialog_button_negative)
        extraButton = window.findViewById(R.id.dialog_button_extra)
        rootView = window.findViewById(R.id.dialog_root)
        rootView.setOnClickListener {
            this.dismiss()
            onCancelListener?.onCancel(this)
        }
        negativeButton.setOnClickListener { this.dismiss() }
    }

    override fun setCancelable(cancelable: Boolean): BottomFormDialog {
        baseDialog.setCancelable(cancelable)
        rootView.setOnClickListener { }
        return this
    }

    fun setTitle(resId: Int): BottomFormDialog {
        titleView.setText(resId)
        return this
    }

    fun setTitle(title: String): BottomFormDialog {
        titleView.text = title
        return this
    }

    fun setForm(form: Form): BottomFormDialog {
        this.form = form
        inputArea.setForm(form)
        return this
    }

    fun getForm(): Form {
        return this.form
    }

    fun setPositiveButton(
        text: String,
        listener: OnCommitListener
    ): BottomFormDialog {
        positiveButton.text = text
        positiveButton.setOnClickListener {
            inputArea.collectUserInput(object : OnCollectFormInputListener {
                override fun onValidatePass() {
                    listener.onCommit(form)
                }

                override fun onValidateError(message: String?) {
                    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                }
            })
        }
        positiveButton.visibility = View.VISIBLE
        return this
    }

    fun setPositiveButton(
        id: Int,
        listener: OnCommitListener
    ): BottomFormDialog {
        this.setPositiveButton(context.getString(id), listener)
        return this
    }

    fun setNegativeButton(
        text: String,
        listener: View.OnClickListener,
    ): BottomFormDialog {
        negativeButton.text = text
        negativeButton.setOnClickListener(listener)
        negativeButton.visibility = View.VISIBLE
        return this
    }

    fun setNegativeButton(
        @StringRes id: Int,
        listener: View.OnClickListener,
    ): BottomFormDialog {
        return this.setNegativeButton(context.getString(id), listener)
    }

    /**
     * 置取消监听器
     */
    fun setOnCancelListener(listener: OnCancelListener) {
        this.onCancelListener = listener
    }

    companion object {
        @JvmStatic
        fun make(context: Context): BottomFormDialog {
            return BottomFormDialog(context)
        }
    }

    interface OnCommitListener {
        fun onCommit(form: Form)
    }

    interface OnCancelListener {
        fun onCancel(dialog: BottomFormDialog)
    }
}