package com.qiplat.open.ui.widget.input

import android.annotation.SuppressLint
import android.content.Context
import android.content.res.TypedArray
import android.text.TextWatcher
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.appcompat.widget.AppCompatEditText
import androidx.appcompat.widget.AppCompatTextView
import androidx.appcompat.widget.LinearLayoutCompat
import com.qiplat.open.ui.R
import com.qiplat.open.ui.module.layout.QiLinearLayout
import com.qiplat.open.ui.util.DensityUtils

/**
 * 文字输入编辑框
 */
open class QiTextInputField @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : LinearLayoutCompat(context, attrs, defStyleAttr) {
    private val titleRoot: QiLinearLayout
    private val titleView: AppCompatTextView
    private val editTextView: AppCompatEditText

    init {
        LayoutInflater.from(context).inflate(R.layout.widget_text_input, this, true)
        titleRoot = findViewById(R.id.title_root)
        titleView = findViewById(R.id.text_input_title)
        editTextView = findViewById(R.id.text_input_edit)

        initAttrs(context, attrs)
    }

    @SuppressLint("Recycle", "CustomViewStyleable")
    private fun initAttrs(context: Context, attrs: AttributeSet?) {
        attrs ?: return
        val typeArray: TypedArray =
            context.obtainStyledAttributes(attrs, R.styleable.TextInputField)
        // 获取信息
        val title = typeArray.getString(R.styleable.TextInputField_text_inputTitle)
        val hint = typeArray.getString(R.styleable.TextInputField_text_inputHint)
        val hideTitle = typeArray.getBoolean(R.styleable.TextInputField_text_titleHidden, false)
        titleView.text = title
        editTextView.hint = hint
        if (hideTitle) {
            hideTitle()
        }
        typeArray.recycle()
    }

    fun getInputType(): Int = editTextView.inputType

    fun setInputType(inputType: Int) {
        editTextView.inputType = inputType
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

    fun getEditView(): AppCompatEditText {
        return editTextView
    }

    fun addTextChangedListener(watcher: TextWatcher?) {
        editTextView.addTextChangedListener(watcher)
    }
}