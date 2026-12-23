package com.qiplat.open.ui.widget.item.setting

import android.content.Context
import android.content.res.TypedArray
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.appcompat.widget.AppCompatTextView
import androidx.appcompat.widget.LinearLayoutCompat
import com.qiplat.open.ui.R


open class QiSettingGroupView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
): LinearLayoutCompat(context, attrs, defStyleAttr) {

    val titleView: AppCompatTextView
    val rootView: LinearLayoutCompat

    init {
        LayoutInflater.from(context).inflate(R.layout.widget_setting_item, this, true)
        titleView = findViewById(R.id.setting_item_title)
        rootView = findViewById(R.id.setting_item_root_layout)
        initAttrs(context, attrs)
    }

    private fun initAttrs(context: Context, attrs: AttributeSet?) {
        attrs ?: return
        // 获取属性
        val typeArray: TypedArray = context.obtainStyledAttributes(attrs, R.styleable.SettingItemView)
        titleView.text = typeArray.getText(R.styleable.SettingItemView_setting_item_title)
        typeArray.recycle()
    }

    fun getTitle(): String {
        return titleView.text.toString()
    }

    fun setTitle(title: String?) {
        titleView.text = title
    }

    open fun addSwitchItem(
        title: String?,
        description: String?,
        state: Boolean
    ): QiTextSwitchItemView {
        val view = QiTextSwitchItemView(context)
        view.setTitle(title)
        view.setDescription(description)
        view.setButtonChecked(state)
        rootView.addView(view)
        return view
    }

    open fun addSwitchItem(
        title: String,
        description: String,
        state: Boolean,
        listener: QiTextSwitchItemView.OnCheckedChangeListener
    ): QiTextSwitchItemView {
        val view = QiTextSwitchItemView(context)
        view.setTitle(title)
        view.setDescription(description)
        view.setButtonChecked(state)
        view.setButtonListener(listener)
        rootView.addView(view)
        return view;
    }

    open fun addSwitchItem(switchItemView: QiTextSwitchItemView) {
        rootView.addView(switchItemView as QiTextSwitchItemView)
    }

    open fun addSwitchItemToFront(
        title: String,
        description: String,
        state: Boolean
    ): QiTextSwitchItemView {
        val view = QiTextSwitchItemView(context)
        view.setTitle(title)
        view.setDescription(description)
        view.setButtonChecked(state)
        rootView.addView(view, 1)
        return view
    }

    open fun addSwitchItemToFront(
        title: String,
        description: String,
        state: Boolean,
        listener: QiTextSwitchItemView.OnCheckedChangeListener
    ): QiTextSwitchItemView {
        val view = QiTextSwitchItemView(context)
        view.setTitle(title)
        view.setDescription(description)
        view.setButtonChecked(state)
        view.setButtonListener(listener)
        rootView.addView(view, 1)
        return view;
    }

    open fun addArrowItem(
        title: String,
        description: String,
        listener: OnClickListener
    ): QiTextArrowItemView {
        val view = QiTextArrowItemView(context)
        view.setTitle(title)
        view.setDescription(description)
        view.setClick(listener)
        rootView.addView(view)
        return view
    }

    open fun addArrowItem(
        title: String,
        description: String,
        defaultText: String,
        listener: OnClickListener
    ) : QiTextArrowItemView {
        val view = QiTextArrowItemView(context)
        view.setTitle(title)
        view.setDescription(description)
        view.setDefaultText(defaultText)
        view.setClick(listener)
        rootView.addView(view)
        return view
    }

    open fun addArrowItem(arrowItemView: QiTextArrowItemView) {
        rootView.addView(arrowItemView as QiTextArrowItemView)
    }

    open fun addArrowItemToFront(
        title: String,
        description: String,
        listener: OnClickListener
    ): QiTextArrowItemView {
        val view = QiTextArrowItemView(context)
        view.setTitle(title)
        view.setDescription(description)
        view.setClick(listener)
        rootView.addView(view, 1)
        return view
    }

    open fun addArrowItemToFront(
        title: String,
        description: String,
        defaultText: String,
        listener: OnClickListener
    ): QiTextArrowItemView {
        val view = QiTextArrowItemView(context)
        view.setTitle(title)
        view.setDescription(description)
        view.setDefaultText(defaultText)
        view.setClick(listener)
        rootView.addView(view, 1)
        return view
    }
}