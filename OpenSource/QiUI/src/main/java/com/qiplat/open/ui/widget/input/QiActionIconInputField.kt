package com.qiplat.open.ui.widget.input

import android.annotation.SuppressLint
import android.content.Context
import android.content.res.TypedArray
import android.graphics.drawable.Drawable
import android.text.TextWatcher
import android.util.AttributeSet
import android.view.View
import android.widget.EditText
import androidx.annotation.DrawableRes
import androidx.appcompat.widget.AppCompatEditText
import androidx.appcompat.widget.AppCompatImageView
import androidx.appcompat.widget.AppCompatTextView
import androidx.appcompat.widget.LinearLayoutCompat
import com.qiplat.open.ui.R
import com.qiplat.open.ui.module.layout.QiLinearLayout
import com.qiplat.open.ui.util.DensityUtils

/**
 * 带操作图标输入框
 */
open class QiActionIconInputField @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : LinearLayoutCompat(context, attrs, defStyleAttr) {

    private var titleRoot: QiLinearLayout
    private var titleView: AppCompatTextView
    private var editTextView: AppCompatEditText
    private var iconActionView: AppCompatImageView
    private var iconClickListener: OnClickListener? = null

    init {
        View.inflate(context, R.layout.widget_text_input_with_icon, this)
        titleRoot = findViewById(R.id.title_root)
        titleView = findViewById(R.id.text_input_title)
        editTextView = findViewById(R.id.text_input_edit)
        iconActionView = findViewById(R.id.input_action_icon)
        initAttrs(context, attrs)
    }

    @SuppressLint("Recycle", "CustomViewStyleable")
    private fun initAttrs(context: Context, attrs: AttributeSet?) {
        val typeArray: TypedArray =
            context.obtainStyledAttributes(attrs, R.styleable.ActionIconInputField)
        // 获取信息
        val title = typeArray.getString(R.styleable.ActionIconInputField_text_inputTitle)
        val hint = typeArray.getString(R.styleable.ActionIconInputField_text_inputHint)
        val titleHidden = typeArray.getBoolean(R.styleable.ActionIconInputField_text_titleHidden, false)
        val icon = typeArray.getDrawable(R.styleable.ActionIconInputField_text_actionIcon)
        titleView.text = title
        editTextView.hint = hint
        if (titleHidden) {
            hideTitle()
        }
        if (icon != null) {
            iconActionView.setImageDrawable(icon)
        }
        typeArray.recycle()

        iconActionView.setOnClickListener {
            iconClickListener?.onClick(it)
        }
    }

    fun getTitle(): String {
        return titleView.text.toString()
    }

    fun setTitle(title: String) {
        titleView.text = title
    }

    fun setTitle(resId: Int) {
        titleView.setText(resId)
    }

    fun getHint(): String {
        return editTextView.hint.toString()
    }

    fun setHint(hint: String) {
        editTextView.hint = hint
    }

    fun setHint(resId: Int) {
        editTextView.setHint(resId)
    }

    fun getText(): String {
        return editTextView.text.toString()
    }

    fun setText(text: String?) {
        editTextView.setText(text)
    }

    fun getEditView(): EditText {
        return editTextView;
    }

    fun setEditHeight(height: Int) {
        val rootView = findViewById<LinearLayoutCompat>(R.id.input_view_root)
        val rootParams = rootView.layoutParams
        rootParams.height = height + DensityUtils.dipToPx(context, 30f)
        rootView.layoutParams = rootParams
        val params = editTextView.layoutParams
        params.height = height
        editTextView.layoutParams = params
    }

    fun setEditSize(size: Float) {
        editTextView.textSize = size
    }

    fun selectAll() {
        editTextView.selectAll()
    }

    fun hideTitle() {
        titleRoot.visibility = View.GONE
    }

    fun addTextChangedListener(watcher: TextWatcher?) {
        editTextView.addTextChangedListener(watcher)
    }

    fun setIconClickListener(listener: OnClickListener?) {
        this.iconClickListener = listener
    }

    fun setActionIcon(@DrawableRes resId: Int) {
        iconActionView.setImageResource(resId)
    }

    fun setActionIcon(drawable: Drawable) {
        iconActionView.setImageDrawable(drawable)
    }
}