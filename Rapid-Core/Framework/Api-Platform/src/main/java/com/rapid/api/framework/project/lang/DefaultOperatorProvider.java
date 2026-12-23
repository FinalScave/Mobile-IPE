package com.rapid.api.framework.project.lang;

import com.rapid.api.component.widget.editor.Editor;

/**
 * 基础符号栏功能实现
 */
public class DefaultOperatorProvider implements OperatorProvider {
    @Override
    public char[] getOperators() {
        return DEFAULT_OPERATORS;
    }

    @Override
    public void performClick(Editor editor, char ch) {
        editor.paste(String.valueOf(ch));
    }
}
