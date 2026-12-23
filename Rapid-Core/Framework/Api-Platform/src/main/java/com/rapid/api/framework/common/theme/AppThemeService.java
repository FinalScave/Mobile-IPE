package com.rapid.api.framework.common.theme;

import com.rapid.framework.LazyComponent;
import com.rapid.internal.extension.ExtensionPoints;
import com.rapid.framework.extension.annotation.AssembleBy;
import com.rapid.framework.extension.annotation.ExtendBy;
import com.rapid.framework.service.Service;
import com.rapid.internal.assembly.common.AppThemeServiceAssembler;

import java.util.List;

/**
 * App主题功能提供器
 */
@ExtendBy(ExtensionPoints.APP_THEME)
@AssembleBy(AppThemeServiceAssembler.class)
public interface AppThemeService extends Service, LazyComponent {
    /**
     * 获取软件主题集
     */
    List<AppTheme> getThemes();

    /**
     * 注册软件主题
     */
    void addTheme(AppTheme theme);

    /**
     * 设置App主题
     * @param theme 主题
     */
    void setTheme(AppTheme theme);

    /**
     * 获取App主题
     */
    AppTheme getTheme();

    /**
     * 获取指定主题
     */
    AppTheme getTheme(String id);

    /**
     * 判断是否为夜间主题
     */
    boolean isDarkTheme();

    /**
     * 播放切换主题动画
     */
    void playChangeModeAnimation();
}