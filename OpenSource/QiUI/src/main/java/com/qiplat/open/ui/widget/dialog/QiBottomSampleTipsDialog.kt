package com.qiplat.open.ui.widget.dialog

import android.content.Context
import android.text.method.ScrollingMovementMethod
import android.view.View
import com.qiplat.open.ui.R
import com.qiplat.open.ui.module.button.QiButton
import com.qiplat.open.ui.module.image.QiImageView
import com.qiplat.open.ui.module.layout.QiLinearLayout
import com.qiplat.open.ui.module.text.QiTextView


/**
 * @description 底部对话框
 * @author haydar
 * @date 9/27/21 3:52 PM
 */
open class QiBottomSampleTipsDialog(context: Context) : BaseBottomDialog(context) {
    private lateinit var rootView: QiLinearLayout
    private lateinit var titleView: QiTextView
    private lateinit var contentView: QiTextView
    private lateinit var contentImageView: QiImageView
    private lateinit var contentParentLayout: QiLinearLayout
    private lateinit var cancelButton: QiButton
    private lateinit var positiveButton: QiButton

    override fun getLayoutId(): Int {
        return R.layout.dialog_picker_bottom
    }

    override fun getThemeStyle(): Int? {
        return R.style.ThemeOverlay_App_BottomSheetTipsDialog
    }


    override fun initOnclick() {
        val window = baseDialog.window!!
        titleView = window.findViewById(R.id.dialog_title)
        contentView = window.findViewById(R.id.dialog_content)
        contentImageView = window.findViewById(R.id.dialog_content_image)
        cancelButton = window.findViewById(R.id.dialog_button_cancel)
        positiveButton = window.findViewById(R.id.dialog_button_positive)
        rootView = window.findViewById(R.id.dialog_root)
        contentParentLayout = window.findViewById(R.id.dialog_content_parent)
        rootView.setOnClickListener { this.dismiss() }
        cancelButton.setOnClickListener { this.dismiss() }
        positiveButton.setOnClickListener { }
    }

    override fun setCancelable(cancelable: Boolean): QiBottomSampleTipsDialog {
        super.setCancelable(cancelable)
        rootView.setOnClickListener { }
        return this
    }

    fun setTitle(resId: Int): QiBottomSampleTipsDialog {
        titleView.setText(resId)
        return this
    }

    fun setTitle(title: String): QiBottomSampleTipsDialog {
        titleView.text = title
        return this
    }

    fun setPositiveButton(text: String, listener: View.OnClickListener): QiBottomSampleTipsDialog {
        positiveButton.text = text
        positiveButton.setOnClickListener(listener)
        return this
    }

    fun setPositiveButton(id: Int, listener: View.OnClickListener): QiBottomSampleTipsDialog {
        positiveButton.setText(id)
        positiveButton.setOnClickListener(listener)
        return this
    }

    fun setNegativeButton(text: String, listener: View.OnClickListener): QiBottomSampleTipsDialog {
        cancelButton.visibility = View.VISIBLE
        cancelButton.text = text
        cancelButton.setOnClickListener(listener)
        return this
    }

    fun setNegativeButton(id: Int, listener: View.OnClickListener): QiBottomSampleTipsDialog {
        cancelButton.visibility = View.VISIBLE
        cancelButton.setText(id)
        cancelButton.setOnClickListener(listener)
        return this
    }

    fun setExtraButton(text: String, listener: View.OnClickListener): QiBottomSampleTipsDialog {
        throw NotImplementedError()
    }

    fun setExtraButton(id: Int, listener: View.OnClickListener): QiBottomSampleTipsDialog {
        throw NotImplementedError()
    }

    fun setContent(resId: Int): QiBottomSampleTipsDialog {
        if (context.getText(resId).length > 200) contentView.movementMethod =
            ScrollingMovementMethod.getInstance()
        contentView.setText(resId)
        return this
    }

    fun setContent(content: String): QiBottomSampleTipsDialog {
        if (content.length > 200) contentView.movementMethod =
            ScrollingMovementMethod.getInstance()
        contentView.text = content
        return this
    }

    fun setContent(content: String, image: Int): QiBottomSampleTipsDialog {
        setContent(content)
        setImageContent(image)
        return this
    }

    fun setImageContent(image: Int): QiBottomSampleTipsDialog {
        contentImageView.setImageResource(image)
        return this
    }

    fun setContent(view: View): QiBottomSampleTipsDialog {
        contentParentLayout.removeAllViews()
        contentParentLayout.addView(view)
        return this
    }

    companion object {
        @JvmStatic
        fun make(context: Context): QiBottomSampleTipsDialog {
            return QiBottomSampleTipsDialog(context)
        }
    }
}