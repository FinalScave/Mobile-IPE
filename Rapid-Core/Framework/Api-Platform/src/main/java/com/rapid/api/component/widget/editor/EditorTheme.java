package com.rapid.api.component.widget.editor;

import com.rapid.api.ext.file.FileSuffixes;
import com.rapid.util.Pair;
import com.rapid.util.function.WithArgCopyable;

import java.io.File;
import java.io.IOException;
import java.util.List;

/**
 * 编辑器主题接口
 * @author Scave
 */
public interface EditorTheme extends WithArgCopyable<EditorTheme, File> {
    String THEME_FILE_NAME = "editor-theme" + FileSuffixes.EDITOR_THEME_FILE;
    /**
     * 编辑器字体
     */
    String APPEARANCE = "APPEARANCE";
    /**
     * 编辑器字体
     */
    String FONT_NAME = "FONT_NAME";
    /**
     * 行距
     */
    String LINE_SPACING = "LINE_SPACING";

    /**
     * 编辑器主题名称
     */
    String getName();

    /**
     * 加载外观配置
     */
    void loadAppearance(EditorAppearance appearance) throws Exception;

    /**
     * 获取外观配置
     */
    EditorAppearance getAppearance();

    /**
     * 加载新的配置组
     * @param configGroups 新的配置组
     */
    void loadColorConfigs(List<? extends ColorConfigGroup> configGroups);

    /**
     * 查询父配置组中的颜色
     * @param parentGroupId 父配置组ID
     * @param parentKey 颜色的Key
     */
    Pair<ColorConfigGroup, ColorConfig> findParentColor(String parentGroupId, String parentKey);

    /**
     * 根据ID查找指定配置组
     * @param id 配置组ID
     */
    ColorConfigGroup findColorConfig(String id);

    /**
     * 获取颜色配置项组
     */
    List<? extends ColorConfigGroup> getColorConfigs();

    /**
     * 获取编辑器主题路径
     */
    File getThemeDir();

    /**
     * 保存主题
     */
    void save() throws IOException;

    /**
     * 克隆一个主题
     */
    @Override
    EditorTheme copy(File newThemeDir);
}
