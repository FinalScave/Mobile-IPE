package com.rapid.android.ui.widget.editor.model;

import io.github.rosemoe.sora.lang.styling.CodeBlock;

/**
 * 书契编辑器区块划线
 * @author Scave
 */
public class QiCodeBlock extends CodeBlock {

    public QiCodeBlock() {
    }

    public QiCodeBlock(int startLine, int startColumn, int endLine, int endColumn) {
        this.startLine = startLine;
        this.startColumn = startColumn;
        this.endLine = endLine;
        this.endColumn = endColumn;
    }
}
