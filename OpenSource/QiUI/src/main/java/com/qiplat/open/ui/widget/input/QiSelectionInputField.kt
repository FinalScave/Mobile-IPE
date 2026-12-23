package com.qiplat.open.ui.widget.input

import android.content.Context
import android.content.res.TypedArray
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.appcompat.widget.AppCompatEditText
import androidx.appcompat.widget.LinearLayoutCompat
import com.qiplat.open.ui.R
import com.qiplat.open.ui.module.button.QiButton
import com.qiplat.open.ui.module.text.QiEditText
import com.qiplat.open.ui.module.text.QiTextView
import com.qiplat.open.ui.util.DensityUtils

/**
 * 选择输入视图
 * @author Scave
 */
open class QiSelectionInputField @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
): LinearLayoutCompat(context, attrs, defStyleAttr) {

    private var selectButton: QiButton
    private var editView: QiEditText
    private var titleView: QiTextView

    init {
        LayoutInflater.from(context).inflate(R.layout.widget_selection_input, this, true)
        titleView = findViewById(R.id.file_input_title)
        editView = findViewById(R.id.file_input_edit)
        selectButton = findViewById(R.id.file_input_button)
        initAttrs(context, attrs)
    }

    private fun initAttrs(context: Context, attrs: AttributeSet?) {
        attrs ?: return
        val typeArray: TypedArray = context.obtainStyledAttributes(attrs, R.styleable.SelectionInputField)
        // 获取信息
        val title = typeArray.getString(R.styleable.SelectionInputField_select_input_title)
        val hint = typeArray.getString(R.styleable.SelectionInputField_select_input_hint)
        val editable = typeArray.getBoolean(R.styleable.SelectionInputField_select_input_editable, true)
        titleView.text = title
        editView.hint = hint
        editView.isEnabled = editable
        typeArray.recycle()
    }

    fun getTitle(): String {
        return titleView.text.toString()
    }

    fun setTitle(title: String) {
        titleView.text = title
    }

    fun getHint(): String {
        return editView.hint.toString()
    }

    fun setHint(hint: String) {
        editView.hint = hint
    }

    fun getText(): String {
        return editView.text.toString()
    }

    fun setText(text: String) {
        editView.setText(text)
    }

    fun setEditHeight(height: Int) {
        val rootView = findViewById<LinearLayoutCompat>(R.id.input_view_root)
        val rootParams = rootView.layoutParams
        rootParams.height = height + DensityUtils.dipToPx(context, 30f)
        rootView.layoutParams = rootParams
        val params = editView.layoutParams
        params.height = height
        editView.layoutParams = params
        selectButton.layoutParams = params
    }

    fun setEditSize(size: Float) {
        editView.textSize = size
    }

    fun setEditable(editable: Boolean) {
        editView.isEnabled = editable;
    }

    fun getEditView(): AppCompatEditText {
        return editView
    }

    fun setSelectButtonListener(listener: OnClickListener) {
        selectButton.setOnClickListener(listener)
    }
}