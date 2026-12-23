package com.rapid.api.component.widget.window;

/**
 * 可进行编辑的视图
 * @author Scave
 */
public interface Editable {
    /**
     * 跳转至指定位置
     * @param line 行号
     * @param column 列号
     */
    void gotoPosition(int line, int column);

    /**
     * 撤销
     */
    void undo();

    /**
     * 重做
     */
    void redo();

    /**
     * 粘贴内容
     * @param text 欲粘贴内容
     */
    void paste(CharSequence text);

    /**
     * 粘贴剪切板内容
     */
    void pasteText();

    /**
     * 对齐代码
     */
    void format();

    /**
     * 复制一行
     */
    void copyLine();

    /**
     * 删除一行
     */
    void deleteLine();

    /**
     * 在指定行列处插入文本
     * @param line 行
     * @param column 列
     * @param text 要插入的文本内容
     */
    void insertText(int line, int column, String text);

    /**
     * 设置光标选中指定行列
     * @param line 行
     * @param column 列
     */
    void setSelection(int line, int column);
}
