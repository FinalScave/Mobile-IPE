package com.rapid.android.ui.widget.editor;

import com.rapid.api.component.widget.window.WindowState;

public class EditorState extends WindowState {
    public int line;
    public int column;
    public int scrollX;
    public int scrollY;
    public float textSize = 15f;

    public EditorState() {
    }

    public EditorState(int line, int column, int scrollX, int scrollY, float textSize) {
        this.line = line;
        this.column = column;
        this.scrollX = scrollX;
        this.scrollY = scrollY;
        this.textSize = textSize;
    }
}
