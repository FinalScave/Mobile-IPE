package com.qiplat.develop.framework.domain.editor.color;

import static com.rapid.api.component.widget.editor.ColorConfig.*;

import com.rapid.api.component.widget.editor.BaseColorConfigGroup;
import com.rapid.api.component.widget.editor.ColorConfig;
import com.rapid.api.component.widget.editor.ColorConfigGroup;
import com.rapid.api.component.widget.editor.EditorTheme;
import com.rapid.api.component.widget.editor.SampleCode;
import com.rapid.util.collection.CollectionUtils;

import java.util.List;

import io.github.rosemoe.sora.widget.schemes.EditorColorScheme;

public class GeneralColorConfigGroup extends BaseColorConfigGroup {
    public final static String ID = "general";

    public GeneralColorConfigGroup() {
        // 绘制相关
        addConfigItem(new ColorConfig(
                EditorColorScheme.LINE_DIVIDER, LINE_DIVIDER, "行号分割线"));
        addConfigItem(new ColorConfig(
                EditorColorScheme.LINE_NUMBER, LINE_NUMBER, "行号"));
        addConfigItem(new ColorConfig(
                EditorColorScheme.LINE_NUMBER_CURRENT, LINE_NUMBER_CURRENT, "当前行行号"));
        addConfigItem(new ColorConfig(
                EditorColorScheme.LINE_NUMBER_BACKGROUND, LINE_NUMBER_BACKGROUND, "行号文本背景色"));
        addConfigItem(new ColorConfig(
                EditorColorScheme.WHOLE_BACKGROUND, WHOLE_BACKGROUND, "背景颜色"));
        addConfigItem(new ColorConfig(
                EditorColorScheme.TEXT_NORMAL, TEXT_NORMAL, "普通文本颜色"));
        addConfigItem(new ColorConfig(
                EditorColorScheme.TEXT_SELECTED, TEXT_SELECTED, "选中文本色"));
        addConfigItem(new ColorConfig(
                EditorColorScheme.SELECTED_TEXT_BACKGROUND, SELECTED_TEXT_BACKGROUND, "选中文本背景色"));
        addConfigItem(new ColorConfig(
                EditorColorScheme.SELECTION_INSERT, SELECTION_INSERT, "光标颜色"));
        addConfigItem(new ColorConfig(
                EditorColorScheme.SELECTION_HANDLE, SELECTION_HANDLE, "选中时光标颜色"));
        addConfigItem(new ColorConfig(
                EditorColorScheme.CURRENT_LINE, CURRENT_LINE, "当前行背景色"));
        addConfigItem(new ColorConfig(
                EditorColorScheme.BLOCK_LINE, BLOCK_LINE, "代码区块划线色"));
        addConfigItem(new ColorConfig(
                EditorColorScheme.BLOCK_LINE_CURRENT, BLOCK_LINE_CURRENT, "当前区块划线色"));
        addConfigItem(new ColorConfig(
                EditorColorScheme.SCROLL_BAR_THUMB, SCROLL_BAR_THUMB, "滚动滑块色"));
        addConfigItem(new ColorConfig(
                EditorColorScheme.SCROLL_BAR_THUMB_PRESSED, SCROLL_BAR_THUMB_PRESSED, "按下时滚动滑块色"));
        addConfigItem(new ColorConfig(
                EditorColorScheme.SCROLL_BAR_TRACK, SCROLL_BAR_TRACK, "滚动条"));
        // 代码提示面板
        addConfigItem(new ColorConfig(
                EditorColorScheme.COMPLETION_WND_BACKGROUND, COMPLETION_WND_BACKGROUND, "代码提示面板背景色"));
        addConfigItem(new ColorConfig(
                EditorColorScheme.COMPLETION_WND_CORNER, COMPLETION_WND_CORNER, "代码提示面板边框色"));
        addConfigItem(new ColorConfig(
                EditorColorScheme.COMPLETION_WND_TEXT_PRIMARY, COMPLETION_WND_TEXT_PRIMARY, "代码提示项文本色"));
        addConfigItem(new ColorConfig(
                EditorColorScheme.COMPLETION_WND_TEXT_SECONDARY, COMPLETION_WND_TEXT_SECONDARY, "代码提示项文本浅色"));
        addConfigItem(new ColorConfig(
                EditorColorScheme.COMPLETION_WND_ITEM_CURRENT, COMPLETION_WND_ITEM_CURRENT, "代码提示项高亮色"));
        // 符号对
        addConfigItem(new ColorConfig(
                EditorColorScheme.HIGHLIGHTED_DELIMITERS_BACKGROUND, HIGHLIGHTED_DELIMITERS_BACKGROUND, "符号对高亮色"));
        addConfigItem(new ColorConfig(
                EditorColorScheme.HIGHLIGHTED_DELIMITERS_UNDERLINE, HIGHLIGHTED_DELIMITERS_UNDERLINE, "符号对下划线色"));
        addConfigItem(new ColorConfig(
                EditorColorScheme.HIGHLIGHTED_DELIMITERS_FOREGROUND, HIGHLIGHTED_DELIMITERS_FOREGROUND, "符号对前景色"));
        // 查找和搜索
        addConfigItem(new ColorConfig(
                EditorColorScheme.MATCHED_TEXT_BACKGROUND, MATCHED_TEXT_BACKGROUND, "查找文本高亮色"));
        addConfigItem(new ColorConfig(
                EditorColorScheme.NON_PRINTABLE_CHAR, NON_PRINTABLE_CHAR, "空白符颜色"));
        // inlay hint
        addConfigItem(new ColorConfig(
                EditorColorScheme.TEXT_INLAY_HINT_FOREGROUND, TEXT_INLAY_HINT_FOREGROUND, "镶嵌文本前景色"));
        addConfigItem(new ColorConfig(
                EditorColorScheme.TEXT_INLAY_HINT_BACKGROUND, TEXT_INLAY_HINT_BACKGROUND, "镶嵌文本背景色"));
        // snippet
        addConfigItem(new ColorConfig(
                EditorColorScheme.SNIPPET_BACKGROUND_EDITING, SNIPPET_BACKGROUND_EDITING, "当前代码片段背景色"));
        addConfigItem(new ColorConfig(
                EditorColorScheme.SNIPPET_BACKGROUND_RELATED, SNIPPET_BACKGROUND_RELATED, "关联代码片段背景色"));
        addConfigItem(new ColorConfig(
                EditorColorScheme.SNIPPET_BACKGROUND_INACTIVE, SNIPPET_BACKGROUND_INACTIVE, "剩余代码片段背景色"));
        // 诊断相关
        addConfigItem(new ColorConfig(
                EditorColorScheme.PROBLEM_ERROR, PROBLEM_ERROR, "错误线颜色"));
        addConfigItem(new ColorConfig(
                EditorColorScheme.PROBLEM_WARNING, PROBLEM_WARNING, "警告线颜色"));
        addConfigItem(new ColorConfig(
                EditorColorScheme.PROBLEM_TYPO, PROBLEM_TYPO, "提示线颜色"));
        addConfigItem(new ColorConfig(
                EditorColorScheme.STRIKETHROUGH, STRIKETHROUGH, "删除线颜色"));
    }

    public GeneralColorConfigGroup(List<ColorConfig> colorConfigs) {
        super(colorConfigs);
    }

    @Override
    public String getLanguageId() {
        return ID;
    }

    @Override
    public String getName() {
        return "编辑器基础";
    }

    @Override
    public SampleCode getSampleCode(EditorTheme editorTheme) {
        return null;
    }

    @Override
    public ColorConfigGroup copy() {
        List<ColorConfig> colorConfigs = CollectionUtils.deepCopy(items);
        return new GeneralColorConfigGroup(colorConfigs);
    }

}
