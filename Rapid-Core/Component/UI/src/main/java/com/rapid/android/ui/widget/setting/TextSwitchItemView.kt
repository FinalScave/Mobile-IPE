package com.rapid.android.ui.widget.setting

import android.content.Context
import android.content.res.TypedArray
import android.util.AttributeSet
import com.rapid.android.ui.R
import com.qiplat.open.ui.widget.item.setting.QiTextSwitchItemView
import com.rapid.api.Platform
import com.rapid.api.component.widget.item.ITextSwitchItemView
import com.rapid.api.framework.common.CommonServiceKeys
import com.rapid.api.framework.common.theme.AppTheme
import com.rapid.framework.extension.SafeCommand
import com.rapid.util.reflect.Reflect

class TextSwitchItemView @JvmOverloads constructor(
    context:Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : QiTextSwitchItemView(context, attrs, defStyleAttr), ITextSwitchItemView {
    private var key: String? = null
    private var listener: ITextSwitchItemView.OnCheckedChangeListener? = null

    init {
        setButtonListener(object : OnCheckedChangeListener {
            override fun onChange(view: QiTextSwitchItemView, isChecked: Boolean) {
                if (key != null) {
                    val sharedPreferences = Platform.getSharedPreferences()
                    sharedPreferences.putBoolean(key, isChecked)
                    sharedPreferences.commit()
                }
                listener?.onChange(this@TextSwitchItemView, isChecked)
            }
        })
        val typeArray: TypedArray = context.obtainStyledAttributes(attrs, R.styleable.TextSwitchItemView)
        key = typeArray.getString(R.styleable.TextSwitchItemView_key)
        typeArray.recycle()
    }

    override fun getKey(): String? {
        return this.key
    }

    override fun setKey(key: String) {
        this.key = key
    }

    /*override fun setItemEnabled(enabled: Boolean) {
        val appThemeProvider = Platform.getService(CommonServiceKeys.APP_THEME)
        val appTheme = appThemeProvider.theme
        if (!enabled) {
            titleView.setTextColor(appTheme.getColor(AppTheme.COLOR_TEXT_SECONDARY))
            switchButton.visibility = GONE
        } else {
            titleView.setTextColor(appTheme.getColor(AppTheme.COLOR_TEXT_PRIMARY))
            switchButton.visibility = VISIBLE
        }
    }*/

    override fun setButtonListener(listener: ITextSwitchItemView.OnCheckedChangeListener?) {
        this.listener = listener
    }

    private fun initViewStyles() {
        val appThemeProvider = Platform.getService(CommonServiceKeys.APP_THEME)
        val appTheme = appThemeProvider.theme
        val colorPrimary = appTheme.getColor(AppTheme.COLOR_PRIMARY)
        if (colorPrimary != 0) {
            try {
                Reflect.on(switchButton).set("checkedColor", colorPrimary)
            } catch (_: Exception) { }
        }
        val itemViewSetter = appTheme.itemViewSetter
        SafeCommand.runUnstable(itemViewSetter) { setter ->
            setter.setContentView(layout)
            setter.setPrimaryTextView(titleView)
            setter.setSecondaryTextView(titleSecondaryView)
        }
    }
}