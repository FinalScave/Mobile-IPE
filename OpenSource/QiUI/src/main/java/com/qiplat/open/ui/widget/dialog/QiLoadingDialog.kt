package com.qiplat.open.ui.widget.dialog;

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.LayoutInflater
import androidx.annotation.StringRes
import androidx.appcompat.app.AlertDialog
import com.qiplat.open.ui.R
import com.qiplat.open.ui.module.progress.QiProgressBar
import com.qiplat.open.ui.module.text.QiTextView

/**
 * 加载对话框实现
 * @author Scave
 */
open class QiLoadingDialog(context: Context) {
    private var baseDialog: AlertDialog
    private var titleView: QiTextView
    private var progressView: QiProgressBar
    private var tipView: QiTextView

    init {
        val rootView = LayoutInflater.from(context).inflate(R.layout.dialog_loading, null)
        val builder = AlertDialog.Builder(context)
        builder.setView(rootView)
        this.baseDialog = builder.create()
        this.baseDialog.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        this.baseDialog.show()

        this.titleView = rootView.findViewById(R.id.loading_dialog_title)
        this.progressView = rootView.findViewById(R.id.loading_dialog_progress)
        this.tipView = rootView.findViewById(R.id.loading_dialog_tip)
    }

    fun getDialog(): Dialog = baseDialog

    fun setTitle(@StringRes resId: Int): QiLoadingDialog {
        titleView.setText(resId)
        return this
    }

    fun setTitle(title: String): QiLoadingDialog {
        titleView.text = title
        return this
    }

    fun setTipText(@StringRes resId: Int): QiLoadingDialog {
        tipView.setText(resId)
        return this
    }

    fun setTipText(text: String): QiLoadingDialog {
        tipView.text = text
        return this
    }

    fun setCancelable(cancelable: Boolean): QiLoadingDialog {
        baseDialog.setCancelable(cancelable)
        return this
    }

    fun show() {
        baseDialog.show()
    }

    fun dismiss() {
        baseDialog.dismiss()
    }

    fun hide() {
        baseDialog.hide()
    }

    companion object{
        @JvmStatic
        fun make(context: Context): QiLoadingDialog {
            return QiLoadingDialog(context)
        }
    }
}
