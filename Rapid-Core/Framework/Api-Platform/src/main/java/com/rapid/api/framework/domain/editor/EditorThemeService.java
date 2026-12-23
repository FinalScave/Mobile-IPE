package com.rapid.api.framework.domain.editor;

import android.net.Uri;

import com.rapid.api.component.widget.editor.ColorConfigGroup;
import com.rapid.api.component.widget.editor.EditorTheme;
import com.rapid.api.ext.file.FileSuffixes;
import com.rapid.framework.LazyComponent;
import com.rapid.internal.assembly.domain.EditorThemeServiceAssembler;
import com.rapid.internal.extension.ExtensionPoints;
import com.rapid.framework.annotation.Experimental;
import com.rapid.framework.annotation.PathSuffix;
import com.rapid.framework.extension.annotation.AssembleBy;
import com.rapid.framework.extension.annotation.ExtendBy;
import com.rapid.framework.service.Service;

import java.util.List;

@ExtendBy(ExtensionPoints.EDITOR_THEME)
@AssembleBy(EditorThemeServiceAssembler.class)
public interface EditorThemeService extends Service, LazyComponent {

    /**
     * 添加一个颜色配置组
     */
    void addColorConfigGroup(ColorConfigGroup colorConfigGroup);

    /**
     * 获取所有颜色配置组
     */
    List<ColorConfigGroup> getColorConfigGroups();

    /**
     * 获取编辑器主题集
     */
    List<EditorTheme> getThemes();

    /**
     * 注册编辑器主题
     * @param theme 编辑器主题
     */
    void addTheme(EditorTheme theme);

    /**
     * 设置编辑器主题
     * @param theme 主题
     */
    boolean setTheme(EditorTheme theme);

    /**
     * 设置编辑器主题路径
     * @param newThemePath 编辑器主题路径
     * @return 返回是否成功
     */
    boolean setTheme(String newThemePath);

    /**
     * 获取编辑器主题
     * @return 返回编辑器主题
     */
    EditorTheme getTheme();

    /**
     * 导入主题
     * @param path 主题文件路径
     */
    boolean importTheme(@PathSuffix(FileSuffixes.EDITOR_THEME_PACKAGE) String path);

    /**
     * 导入主题
     * @param uri 主题文件Uri
     */
    @Experimental
    boolean importTheme(Uri uri);

    /**
     * 导出主题
     */
    boolean exportTheme();

    /**
     * 检查编辑器主题是否已初始化
     */
    void checkDefaultEditorThemes();
}