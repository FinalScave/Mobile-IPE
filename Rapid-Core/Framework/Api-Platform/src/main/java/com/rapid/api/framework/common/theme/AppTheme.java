package com.rapid.api.framework.common.theme;

import com.rapid.api.R;
import com.rapid.api.framework.common.theme.style.InputViewSetter;
import com.rapid.api.framework.common.theme.style.ItemViewSetter;
import com.rapid.api.framework.common.theme.style.PageViewSetter;
import com.rapid.api.framework.common.theme.style.ToolViewSetter;
import com.rapid.framework.annotation.Unstable;

/**
 * App主题接口
 * @author Scave
 */
@Unstable("Wait for new ui")
public interface AppTheme {

    int COLOR_PRIMARY = R.attr.colorPrimary;
    int COLOR_ON_PRIMARY = R.attr.colorOnPrimary;
    int COLOR_PRIMARY_DARK = R.attr.colorPrimaryDark;
    int COLOR_STATUS_BAR = android.R.attr.statusBarColor;
    int COLOR_WINDOW_BACKGROUND = android.R.attr.windowBackground;
    int COLOR_TEXT_PRIMARY = android.R.attr.textColorPrimary;
    int COLOR_TEXT_SECONDARY = android.R.attr.textColorSecondary;
    int COLOR_CONTROL_ACTIVE = 0;
    int COLOR_LOG_INFO = 10;
    int COLOR_LOG_DEBUG = COLOR_LOG_INFO + 1;
    int COLOR_LOG_WARNING = COLOR_LOG_INFO + 2;
    int COLOR_LOG_ERROR = COLOR_LOG_INFO + 3;
    int COLOR_MSG_INFO = 20;
    int COLOR_MSG_WARNING = COLOR_MSG_INFO + 1;
    int COLOR_MSG_ERROR = COLOR_MSG_INFO + 2;


    /**
     * 获取主题ID
     * @return 主题ID
     */
    String getId();

    /**
     * 获取主题名称
     * @return 主题名称
     */
    String getName();

    /**
     * 是否为暗色主题
     * @return 如果为暗色主题返回true，否则false
     */
    boolean isDarkTheme();

    /**
     * 是否为暗色状态栏
     * @return 如果是暗色状态栏主题，请返回true
     */
    boolean isDarkStatusBar();

    /**
     * 获取属性值颜色
     * @param attr 颜色值属性定义
     * @return 对应的属性值颜色，如果没有，则返回0
     */
    int getColor(int attr);

    /**
     * 获取属性值颜色
     * @param attr 颜色值属性定义
     * @param defaultColor 取不到指定颜色的默认值
     */
    int getColor(int attr, int defaultColor);

    /**
     * 获取界面View设置器
     */
    PageViewSetter getPageViewSetter();

    /**
     * 获取列表项View设置器
     */
    ItemViewSetter getItemViewSetter();

    /**
     * 获取工具View设置器
     */
    ToolViewSetter getToolViewSetter();

    /**
     * 获取输入View设置器
     */
    InputViewSetter getInputViewSetter();
}
