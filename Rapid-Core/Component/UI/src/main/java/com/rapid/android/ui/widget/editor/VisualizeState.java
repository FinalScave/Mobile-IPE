package com.rapid.android.ui.widget.editor;

public class VisualizeState extends EditorState {
    public boolean editMode;

    public VisualizeState() {
    }

    public VisualizeState(VisualizeState other) {
        this.line = other.line;
        this.column = other.column;
        this.scrollX = other.scrollX;
        this.scrollY = other.scrollY;
        this.textSize = other.textSize;
        this.editMode = other.editMode;
    }

    public VisualizeState(int line, int column, int scrollX, int scrollY, float textSize, boolean editMode) {
        super(line, column, scrollX, scrollY, textSize);
        this.editMode = editMode;
    }
}
