package com.qiplat.open.ui.widget.item.setting

import android.annotation.SuppressLint
import android.content.Context
import android.content.res.TypedArray
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import android.util.TypedValue
import android.view.LayoutInflater
import androidx.appcompat.widget.AppCompatTextView
import androidx.appcompat.widget.LinearLayoutCompat
import com.qiplat.open.ui.R
import com.qiplat.open.ui.util.VibratorUtils
import com.suke.widget.SwitchButton

open class QiTextSwitchItemView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
): LinearLayoutCompat(context, attrs, defStyleAttr) {

    val layout: LinearLayoutCompat
    val titleView: AppCompatTextView
    val titleSecondaryView: AppCompatTextView
    val switchButton: SwitchButton
    private var listener: SwitchButton.OnCheckedChangeListener? = null

    init {
        LayoutInflater.from(context).inflate(R.layout.widget_text_switch_item, this, true)
        titleView = findViewById(R.id.switch_item_title)
        titleSecondaryView = findViewById(R.id.switch_item_title_n)
        switchButton = findViewById(R.id.switch_item_switch_button)
        layout = findViewById(R.id.switch_item_layout)
        switchButton.setOnCheckedChangeListener { view, isChecked ->
            listener?.onCheckedChanged(view, isChecked)
        }
        initAttrs(context, attrs)
    }

    @SuppressLint("Recycle")
    private fun initAttrs(context: Context, attrs: AttributeSet?) {
        attrs ?: return
        // 获取属性
        val typeArray: TypedArray = context.obtainStyledAttributes(attrs, R.styleable.TextSwitchItemView)
        titleView.text = typeArray.getText(R.styleable.TextSwitchItemView_text_switch_item_title)
        val secondTitle = typeArray.getText(R.styleable.TextSwitchItemView_text_switch_item_title_secondary)
        val defaultChecked = typeArray.getBoolean(R.styleable.TextSwitchItemView_text_switch_button_checked, false)
        // 初始化字体大小
        titleSecondaryView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14F)
        // 判断次标题是否存在
        if (secondTitle == null)
            titleSecondaryView.visibility = GONE
        else
            titleSecondaryView.text = secondTitle

        // 设置默认选中
        switchButton.isChecked = defaultChecked

        // 默认监听事件
        this.listener = SwitchButton.OnCheckedChangeListener { _, _ -> VibratorUtils.tick(context) }
    }

    override fun setBackground(drawable: Drawable) {
        layout.background = drawable
    }

    fun getTitle(): String {
        return titleView.text.toString()
    }

    fun setTitle(title: String?) {
        titleView.text = title
    }

    fun getDescription(): String {
        return titleSecondaryView.text.toString()
    }

    fun setDescription(description: String?) {
        titleSecondaryView.text = description
    }

    fun isButtonChecked(): Boolean {
        return switchButton.isChecked
    }

    fun setButtonChecked(checked: Boolean) {
        switchButton.isChecked = checked
    }

    fun setButtonListener(listener: OnCheckedChangeListener) {
        this.listener = SwitchButton.OnCheckedChangeListener { view, isChecked ->
            run {
                VibratorUtils.tick(context)
                listener.onChange(this, isChecked)
            }
        }
    }

    interface OnCheckedChangeListener {
        fun onChange(view: QiTextSwitchItemView, isChecked: Boolean)
    }
}