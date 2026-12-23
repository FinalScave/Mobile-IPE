package com.qiplat.open.ui.widget.dialog

import android.app.Dialog
import android.content.Context
import android.view.WindowManager
import android.widget.TextView
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.qiplat.open.ui.R

/**
 * @description 底部对话框
 * @author haydar
 */
abstract class BaseBottomDialog(val context: Context) {
    protected val baseDialog: BottomSheetDialog

    init {
        //创建一个任意的对话框
        val style = getThemeStyle()
        baseDialog = if (style != null) {
            BottomSheetDialog(context, style)
        } else {
            BottomSheetDialog(context)
        }

        baseDialog.setContentView(TextView(context))
        baseDialog.show()
        // 初始化窗口信息
        this.initialize()
        // 初始化点击事件
        this.initOnclick()
    }

    protected fun initialize() {
        val window = baseDialog.window!!
        // 加载布局
        window.setContentView(getLayoutId())
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE)
        window.setWindowAnimations(R.style.DialogAnimation)
    }

    protected abstract fun getLayoutId(): Int
    protected open fun getThemeStyle(): Int? {
        return R.style.ThemeOverlay_App_BottomSheetDialog
    }

    protected abstract fun initOnclick()

    fun getDialog(): Dialog = baseDialog

    open fun setCancelable(cancelable: Boolean): BaseBottomDialog {
        baseDialog.setCancelable(cancelable)
        return this
    }

    open fun show() {
        baseDialog.show()
    }

    open fun dismiss() {
        baseDialog.dismiss()
    }

    open fun hide() {
        baseDialog.hide()
    }
}