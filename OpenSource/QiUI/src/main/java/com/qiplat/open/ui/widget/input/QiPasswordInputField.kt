package com.qiplat.open.ui.widget.input

import android.content.Context
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.util.AttributeSet
import com.qiplat.open.ui.R

/**
 * 密码输入框
 */
open class QiPasswordInputField @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : QiActionIconInputField(context, attrs, defStyleAttr) {

    private var isPasswordHidden = true

    init {
        var passwordHidden = true
        attrs?.let {
            context.obtainStyledAttributes(it, R.styleable.PasswordInputField).apply {
                passwordHidden = this.getBoolean(
                    R.styleable.PasswordInputField_password_hidden,
                    true
                )
                this.recycle()
            }
        }
        setIconClickListener {
            hideOrShowPassword(!isPasswordHidden)
        }
        if (passwordHidden) {
            hideOrShowPassword(true)
        }
    }

    private fun hideOrShowPassword(isHide: Boolean) {
        val method =
            if (isHide) PasswordTransformationMethod.getInstance()
            else HideReturnsTransformationMethod.getInstance()
        val icon = if (isHide) R.drawable.ic_password_view else R.drawable.ic_password_hide
        getEditView().transformationMethod = method
        setActionIcon(icon)
        isPasswordHidden = isHide
    }
}