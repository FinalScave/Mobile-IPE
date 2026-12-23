package com.qiplat.open.ui.widget.dialog

import android.content.Context
import android.view.View
import androidx.annotation.StringRes
import com.qiplat.open.ui.R
import com.qiplat.open.ui.module.button.QiButton
import com.qiplat.open.ui.module.layout.QiLinearLayout
import com.qiplat.open.ui.module.text.QiTextView
import com.qiplat.open.ui.widget.item.setting.QiTextSwitchItemView


/**
 * @description 底部开关对话框
 * @author Scave
 */
open class QiBottomSwitchDialog(context: Context) : BaseBottomDialog(context) {
    private lateinit var rootView: QiLinearLayout
    private lateinit var titleView: QiTextView
    private lateinit var switchView: QiTextSwitchItemView
    private lateinit var contentParentLayout: QiLinearLayout
    private lateinit var positiveButton: QiButton
    private lateinit var negativeButton: QiButton
    private lateinit var extraButton: QiButton

    override fun getLayoutId(): Int {
        return R.layout.dialog_bottom_switch
    }

    override fun initOnclick() {
        val window = baseDialog.window!!
        titleView = window.findViewById(R.id.dialog_title)
        switchView = window.findViewById(R.id.dialog_switch)
        positiveButton = window.findViewById(R.id.dialog_button_positive)
        negativeButton = window.findViewById(R.id.dialog_button_negative)
        extraButton = window.findViewById(R.id.dialog_button_extra)
        rootView = window.findViewById(R.id.dialog_root)
        contentParentLayout = window.findViewById(R.id.dialog_content_parent)
        rootView.setOnClickListener { this.dismiss() }
        negativeButton.setOnClickListener { this.dismiss() }
    }

    override fun setCancelable(cancelable: Boolean): QiBottomSwitchDialog {
        baseDialog.setCancelable(cancelable)
        rootView.setOnClickListener { }
        return this
    }

    fun setTitle(resId: Int): QiBottomSwitchDialog {
        titleView.setText(resId)
        return this
    }

    fun setTitle(title: String): QiBottomSwitchDialog {
        titleView.text = title
        return this
    }

    fun setSwitchButton(
        title: String,
        desc: String,
        isChecked: Boolean
    ): QiBottomSwitchDialog {
        switchView.setTitle(title)
        switchView.setDescription(desc)
        switchView.setButtonChecked(isChecked)
        return this
    }

    fun setPositiveButton(
        text: String,
        listener: View.OnClickListener,
    ): QiBottomSwitchDialog {
        positiveButton.text = text
        positiveButton.setOnClickListener(listener)
        positiveButton.visibility = View.VISIBLE
        return this
    }

    fun setPositiveButton(
        @StringRes id: Int,
        listener: View.OnClickListener,
    ): QiBottomSwitchDialog {
        return this.setPositiveButton(context.getString(id), listener)
    }

    fun setNegativeButton(
        text: String,
        listener: View.OnClickListener,
    ): QiBottomSwitchDialog {
        negativeButton.text = text
        negativeButton.setOnClickListener(listener)
        negativeButton.visibility = View.VISIBLE
        return this
    }

    fun setNegativeButton(
        @StringRes id: Int,
        listener: View.OnClickListener,
    ): QiBottomSwitchDialog {
        return this.setNegativeButton(context.getString(id), listener)
    }

    fun setExtraButton(
        text: String,
        listener: View.OnClickListener,
    ): QiBottomSwitchDialog {
        extraButton.text = text
        extraButton.setOnClickListener(listener)
        extraButton.visibility = View.VISIBLE
        return this
    }

    fun setExtraButton(
        @StringRes id: Int,
        listener: View.OnClickListener,
    ): QiBottomSwitchDialog {
        return this.setExtraButton(context.getString(id), listener)
    }

    fun isSwitchChecked(): Boolean {
        return switchView.isButtonChecked()
    }

    companion object {
        @JvmStatic
        fun make(context: Context): QiBottomSwitchDialog {
            return QiBottomSwitchDialog(context)
        }
    }
}