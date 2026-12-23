package com.rapid.android.ui.widget.editor.highlight;

import com.rapid.api.component.widget.editor.HighlightToken;

import io.github.rosemoe.sora.lang.styling.TextStyle;
import io.github.rosemoe.sora.widget.schemes.EditorColorScheme;

/**
 * 风格定义
 * @author Scave
 */
public final class StyleMaker {

    public static long forText() {
        return TextStyle.makeStyle(EditorColorScheme.TEXT_NORMAL);
    }

    public static long forString() {
        return TextStyle.makeStyle(HighlightToken.STRING);
    }

    public static long forLiteral() {
        return TextStyle.makeStyle(HighlightToken.LITERAL);
    }

    public static long forComment() {
        return TextStyle.makeStyle(HighlightToken.COMMENT,
                0, false, true, false);
    }

    public static long forOperator() {
        return TextStyle.makeStyle(HighlightToken.OPERATOR);
    }

    public static long forKeyword() {
        return TextStyle.makeStyle(HighlightToken.KEYWORD,
                0, true, false, false);
    }

    public static long forKeywordNoBold() {
        return TextStyle.makeStyle(HighlightToken.KEYWORD);
    }

    public static long make(int highlightToken) {
        return TextStyle.makeStyle(highlightToken);
    }
}
