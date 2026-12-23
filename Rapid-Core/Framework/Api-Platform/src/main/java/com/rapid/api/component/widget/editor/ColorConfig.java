package com.rapid.api.component.widget.editor;

import com.rapid.util.function.Copyable;

public final class ColorConfig implements Copyable<ColorConfig> {
    public static final String PROBLEM_TYPO = "PROBLEM_TYPO";
    public static final String PROBLEM_WARNING = "PROBLEM_WARNING";
    public static final String PROBLEM_ERROR = "PROBLEM_ERROR";
    public static final String STICKY_SCROLL_DIVIDER = "STICKY_SCROLL_DIVIDER";
    public static final String STRIKETHROUGH = "STRIKETHROUGH";
    public static final String DIAGNOSTIC_TOOLTIP_ACTION = "DIAGNOSTIC_TOOLTIP_ACTION";
    public static final String DIAGNOSTIC_TOOLTIP_DETAILED_MSG = "DIAGNOSTIC_TOOLTIP_DETAILED_MSG";
    public static final String DIAGNOSTIC_TOOLTIP_BRIEF_MSG = "DIAGNOSTIC_TOOLTIP_BRIEF_MSG";
    public static final String DIAGNOSTIC_TOOLTIP_BACKGROUND = "DIAGNOSTIC_TOOLTIP_BACKGROUND";
    public static final String FUNCTION_CHAR_BACKGROUND_STROKE = "FUNCTION_CHAR_BACKGROUND_STROKE";
    public static final String HARD_WRAP_MARKER = "HARD_WRAP_MARKER";
    public static final String TEXT_INLAY_HINT_FOREGROUND = "TEXT_INLAY_HINT_FOREGROUND";
    public static final String TEXT_INLAY_HINT_BACKGROUND = "TEXT_INLAY_HINT_BACKGROUND";
    public static final String SNIPPET_BACKGROUND_EDITING = "SNIPPET_BACKGROUND_EDITING";
    public static final String SNIPPET_BACKGROUND_RELATED = "SNIPPET_BACKGROUND_RELATED";
    public static final String SNIPPET_BACKGROUND_INACTIVE = "SNIPPET_BACKGROUND_INACTIVE";
    public static final String SIDE_BLOCK_LINE = "SIDE_BLOCK_LINE";
    public static final String NON_PRINTABLE_CHAR = "NON_PRINTABLE_CHAR";
    public static final String TEXT_SELECTED = "TEXT_SELECTED";
    public static final String MATCHED_TEXT_BACKGROUND = "MATCHED_TEXT_BACKGROUND";
    public static final String COMPLETION_WND_CORNER = "COMPLETION_WND_CORNER";
    public static final String COMPLETION_WND_BACKGROUND = "COMPLETION_WND_BACKGROUND";
    public static final String COMPLETION_WND_TEXT_PRIMARY = "COMPLETION_WND_TEXT_PRIMARY";
    public static final String COMPLETION_WND_TEXT_SECONDARY = "COMPLETION_WND_TEXT_SECONDARY";
    public static final String COMPLETION_WND_ITEM_CURRENT = "COMPLETION_WND_ITEM_CURRENT";
    public static final String LINE_BLOCK_LABEL = "LINE_BLOCK_LABEL";
    public static final String HIGHLIGHTED_DELIMITERS_BACKGROUND = "HIGHLIGHTED_DELIMITERS_BACKGROUND";
    public static final String HIGHLIGHTED_DELIMITERS_UNDERLINE = "HIGHLIGHTED_DELIMITERS_UNDERLINE";
    public static final String HIGHLIGHTED_DELIMITERS_FOREGROUND = "HIGHLIGHTED_DELIMITERS_FOREGROUND";
    public static final String LINE_NUMBER_PANEL_TEXT = "LINE_NUMBER_PANEL_TEXT";
    public static final String LINE_NUMBER_PANEL = "LINE_NUMBER_PANEL";
    public static final String BLOCK_LINE_CURRENT = "BLOCK_LINE_CURRENT";
    public static final String BLOCK_LINE = "BLOCK_LINE";
    public static final String SCROLL_BAR_TRACK = "SCROLL_BAR_TRACK";
    public static final String SCROLL_BAR_THUMB_PRESSED = "SCROLL_BAR_THUMB_PRESSED";
    public static final String SCROLL_BAR_THUMB = "SCROLL_BAR_THUMB";
    public static final String UNDERLINE = "UNDERLINE";
    public static final String CURRENT_LINE = "CURRENT_LINE";
    public static final String SELECTION_HANDLE = "SELECTION_HANDLE";
    public static final String SELECTION_INSERT = "SELECTION_INSERT";
    public static final String SELECTED_TEXT_BACKGROUND = "SELECTED_TEXT_BACKGROUND";
    public static final String TEXT_NORMAL = "TEXT_NORMAL";
    public static final String WHOLE_BACKGROUND = "WHOLE_BACKGROUND";
    public static final String LINE_NUMBER_BACKGROUND = "LINE_NUMBER_BACKGROUND";
    public static final String LINE_NUMBER_CURRENT = "LINE_NUMBER_CURRENT";
    public static final String LINE_NUMBER = "LINE_NUMBER";
    public static final String LINE_DIVIDER = "LINE_DIVIDER";

    // 高亮
    public static final String KEYWORD = "KEYWORD";
    public static final String COMMENT = "COMMENT";
    public static final String LITERAL = "LITERAL";
    public static final String STRING = "STRING";
    public static final String OPERATOR = "OPERATOR";
    public static final String VARIABLE = "VARIABLE";
    public static final String FUNCTION = "FUNCTION";
    public static final String CLASS = "CLASS";

    public final int highlightToken;
    public final String key;
    public final String name;
    public int color = 0;
    /**
     * 父配置组中颜色Key，如果指定，则默认继承其颜色值
     */
    public String parentKey;

    private ColorConfig(int highlightToken, String key, String name, int color, String parentKey) {
        this.highlightToken = highlightToken;
        this.key = key;
        this.name = name;
        this.color = color;
        this.parentKey = parentKey;
    }

    public ColorConfig(int highlightToken, String key, String name) {
        this.highlightToken = highlightToken;
        this.key = key;
        this.name = name;
    }

    public ColorConfig(int highlightToken, String key, String name, int color) {
        this.highlightToken = highlightToken;
        this.key = key;
        this.name = name;
        this.color = color;
    }

    public ColorConfig(int highlightToken, String key, String name, String parentKey) {
        this.highlightToken = highlightToken;
        this.key = key;
        this.name = name;
        this.parentKey = parentKey;
    }

    @Override
    public ColorConfig copy() {
        return new ColorConfig(highlightToken, key, name, color, parentKey);
    }
}
