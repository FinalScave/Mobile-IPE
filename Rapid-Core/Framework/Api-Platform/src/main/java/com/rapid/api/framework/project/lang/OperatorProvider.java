package com.rapid.api.framework.project.lang;

import com.rapid.api.component.widget.editor.Editor;

/**
 * 符号栏功能引擎接口
 */
public interface OperatorProvider {

    char[] DEFAULT_OPERATORS = {
            '(', ')', '.', ',', '=', ';',
            '"', '{', '}', '[', ']', ':',
            '+', '-', '/', '*', '@', '\'',
            '<', '>', '!', '|', '&', '?', '%', '^'
    };

    /**
     * 获取符号集
     */
    char[] getOperators();

    /**
     * 执行点击动作
     * @param editor 编辑器对象
     * @param ch 符号
     */
    void performClick(Editor editor, char ch);
}
