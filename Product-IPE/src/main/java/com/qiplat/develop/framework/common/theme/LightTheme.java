package com.qiplat.develop.framework.common.theme;

import android.content.Context;

import com.rapid.api.framework.common.CommonDataKeys;
import com.rapid.api.framework.common.theme.base.BaseAppTheme;
import com.rapid.api.framework.common.theme.style.InputViewSetter;
import com.rapid.api.framework.common.theme.style.ItemViewSetter;
import com.rapid.api.framework.common.theme.style.PageViewSetter;
import com.rapid.api.framework.common.theme.style.ToolViewSetter;
import com.qiplat.develop.R;
import com.rapid.framework.Rapid;

/**
 * 亮主题实现
 *
 * @author Scave
 */
public class LightTheme extends BaseAppTheme {
    public final static String ID = "defaultLight";

    @Override
    public String getId() {
        return ID;
    }

    @Override
    public String getName() {
        Context context = Rapid.getInstance().getData(CommonDataKeys.APPLICATION_CONTEXT);
        return context.getString(R.string.name_app_theme_default_light);
    }

    @Override
    public boolean isDarkTheme() {
        return false;
    }

    @Override
    public boolean isDarkStatusBar() {
        return true;
    }

    @Override
    public PageViewSetter getPageViewSetter() {
        return null;
    }

    @Override
    public ItemViewSetter getItemViewSetter() {
        return null;
    }

    @Override
    public ToolViewSetter getToolViewSetter() {
        return null;
    }

    @Override
    public InputViewSetter getInputViewSetter() {
        return null;
    }
}