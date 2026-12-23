package com.qiplat.open.ui.widget.item.setting

import android.annotation.SuppressLint
import android.content.Context
import android.content.res.TypedArray
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import android.util.TypedValue
import android.view.LayoutInflater
import androidx.appcompat.widget.AppCompatImageView
import androidx.appcompat.widget.AppCompatTextView
import androidx.appcompat.widget.LinearLayoutCompat
import com.qiplat.open.ui.R

open class QiTextArrowItemView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
): LinearLayoutCompat(context, attrs, defStyleAttr) {
    val root: LinearLayoutCompat
    val titleView: AppCompatTextView
    val titleSecondaryView: AppCompatTextView
    val defaultView: AppCompatTextView
    val iconView: AppCompatImageView

    init {
        LayoutInflater.from(context).inflate(R.layout.widget_text_arrow_item, this, true)
        titleView = findViewById(R.id.text_item_title)
        titleSecondaryView = findViewById(R.id.text_item_title_n)
        defaultView = findViewById(R.id.text_item_default)
        iconView = findViewById(R.id.arrow_item_icon)
        root = findViewById(R.id.text_item_layout)
        initAttrs(context, attrs)
    }

    @SuppressLint("Recycle")
    private fun initAttrs(context: Context, attrs: AttributeSet?) {
        attrs ?: return
        // 获取属性
        val typeArray: TypedArray =
            context.obtainStyledAttributes(attrs, R.styleable.TextArrowItemView)
        titleView.text = typeArray.getText(R.styleable.TextArrowItemView_text_arrow_item_title)
        val secondTitle =
            typeArray.getText(R.styleable.TextArrowItemView_text_arrow_item_title_secondary)
        val defaultText =
            typeArray.getText(R.styleable.TextArrowItemView_text_arrow_item_default_text)
        // 初始化字体大小
        titleSecondaryView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14F)
        // 判断次标题是否存在
        if (secondTitle == null)
            titleSecondaryView.visibility = GONE
        else
            titleSecondaryView.text = secondTitle

        // 判断默认选项是否存在
        if (defaultText == null)
            defaultView.visibility = GONE
        else
            defaultView.text = defaultText
    }



    override fun setBackground(drawable: Drawable) {
        root.background = drawable
    }

    fun getTitle(): String {
        return titleView.text.toString()
    }

    fun setTitle(title: String) {
        titleView.text = title
    }

    fun getDescription(): String {
        return titleSecondaryView.text.toString()
    }

    fun setDescription(description: String) {
        titleSecondaryView.text = description
    }

    fun getDefaultText(): String {
        return defaultView.text.toString()
    }
    fun setDefaultText(text: String) {
        defaultView.text = text
    }

    fun setClick(listener: OnClickListener) {
        root.setOnClickListener(listener)
    }

    open fun setItemEnabled(enable: Boolean) {
        root.isClickable = enable
    }

    fun setLongClick(listener: OnLongClickListener) {
        root.setOnLongClickListener(listener)
    }
}