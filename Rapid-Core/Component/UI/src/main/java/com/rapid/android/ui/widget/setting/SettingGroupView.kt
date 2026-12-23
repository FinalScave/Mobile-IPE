package com.rapid.android.ui.widget.setting

import android.content.Context
import android.util.AttributeSet
import com.qiplat.open.ui.widget.item.setting.QiSettingGroupView
import com.rapid.api.Platform
import com.rapid.api.component.widget.item.ISettingGroupView
import com.rapid.api.component.widget.item.ITextArrowItemView
import com.rapid.api.component.widget.item.ITextSwitchItemView
import com.rapid.api.framework.common.CommonServiceKeys
import com.rapid.framework.extension.SafeCommand

class SettingGroupView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
): QiSettingGroupView(context, attrs, defStyleAttr), ISettingGroupView {
    override fun addSwitchItem(
        title: String?,
        description: String?,
        state: Boolean
    ): TextSwitchItemView {
        val view = TextSwitchItemView(context)
        view.setTitle(title)
        view.setDescription(description)
        view.setButtonChecked(state)
        rootView.addView(view)
        return view
    }

    override fun addSwitchItem(
        title: String,
        description: String,
        state: Boolean,
        listener: ITextSwitchItemView.OnCheckedChangeListener
    ): TextSwitchItemView {
        val view = TextSwitchItemView(context)
        view.setTitle(title)
        view.setDescription(description)
        view.setButtonChecked(state)
        view.setButtonListener(listener)
        rootView.addView(view)
        return view
    }

    override fun addSwitchItemToFront(
        title: String,
        description: String,
        state: Boolean
    ): TextSwitchItemView {
        val view = TextSwitchItemView(context)
        view.setTitle(title)
        view.setDescription(description)
        view.setButtonChecked(state)
        rootView.addView(view, 1)
        return view
    }

    override fun addSwitchItemToFront(
        title: String,
        description: String,
        state: Boolean,
        listener: ITextSwitchItemView.OnCheckedChangeListener
    ): TextSwitchItemView {
        val view = TextSwitchItemView(context)
        view.setTitle(title)
        view.setDescription(description)
        view.setButtonChecked(state)
        view.setButtonListener(listener)
        rootView.addView(view, 1)
        return view;
    }

    override fun addSwitchItem(
        title: String,
        description: String,
        key: String,
        state: Boolean
    ): TextSwitchItemView {
        val view = TextSwitchItemView(context)
        view.setTitle(title)
        view.setDescription(description)
        view.setKey(key)
        view.setButtonChecked(state)
        rootView.addView(view)
        return view
    }

    override fun addSwitchItem(
        title: String,
        description: String,
        key: String,
        state: Boolean,
        listener: ITextSwitchItemView.OnCheckedChangeListener
    ): TextSwitchItemView {
        val view = TextSwitchItemView(context)
        view.setTitle(title)
        view.setDescription(description)
        view.setKey(key)
        view.setButtonChecked(state)
        view.setButtonListener(listener)
        rootView.addView(view)
        return view
    }

    override fun addSwitchItem(switchItemView: ITextSwitchItemView?) {
        super.addSwitchItem(switchItemView as TextSwitchItemView)
    }

    override fun addSwitchItemToFront(
        title: String,
        description: String,
        key: String,
        state: Boolean
    ): TextSwitchItemView {
        val view = TextSwitchItemView(context)
        view.setTitle(title)
        view.setDescription(description)
        view.setKey(key)
        view.setButtonChecked(state)
        rootView.addView(view, 1)
        return view
    }

    override fun addSwitchItemToFront(
        title: String,
        description: String,
        key: String,
        state: Boolean,
        listener: ITextSwitchItemView.OnCheckedChangeListener
    ): TextSwitchItemView {
        val view = TextSwitchItemView(context)
        view.setTitle(title)
        view.setDescription(description)
        view.setKey(key)
        view.setButtonChecked(state)
        view.setButtonListener(listener)
        rootView.addView(view, 1)
        return view
    }

    override fun addArrowItem(
        title: String,
        description: String,
        listener: OnClickListener
    ): TextArrowItemView {
        val view = TextArrowItemView(context)
        view.setTitle(title)
        view.setDescription(description)
        view.setClick(listener)
        rootView.addView(view)
        return view
    }

    override fun addArrowItem(
        title: String,
        description: String,
        defaultText: String,
        listener: OnClickListener
    ) : TextArrowItemView {
        val view = TextArrowItemView(context)
        view.setTitle(title)
        view.setDescription(description)
        view.setDefaultText(defaultText)
        view.setClick(listener)
        rootView.addView(view)
        return view
    }

    override fun addArrowItem(arrowItemView: ITextArrowItemView?) {
        super.addArrowItem(arrowItemView as TextArrowItemView)
    }

    override fun addArrowItemToFront(
        title: String,
        description: String,
        listener: OnClickListener
    ): TextArrowItemView {
        val view = TextArrowItemView(context)
        view.setTitle(title)
        view.setDescription(description)
        view.setClick(listener)
        rootView.addView(view, 1)
        return view
    }

    override fun addArrowItemToFront(
        title: String,
        description: String,
        defaultText: String,
        listener: OnClickListener
    ): TextArrowItemView {
        val view = TextArrowItemView(context)
        view.setTitle(title)
        view.setDescription(description)
        view.setDefaultText(defaultText)
        view.setClick(listener)
        rootView.addView(view, 1)
        return view
    }

    private fun initViewStyles() {
        val appThemeService = Platform.getService(CommonServiceKeys.APP_THEME)
        val appTheme = appThemeService.theme
        val itemViewSetter = appTheme.itemViewSetter
        SafeCommand.runUnstable(itemViewSetter) { setter ->
            setter.setContentView(rootView)
            setter.setPrimaryTextView(titleView)
        }
    }

    override fun removeAllItem() {
        rootView.removeAllViews()
    }
}
