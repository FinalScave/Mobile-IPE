package com.rapid.api.component.widget.window;

import com.rapid.api.component.widget.editor.Editor;

public interface CodeVisualizable extends Editor {
    /**
     * 获取Editor对象
     */
    Editor getEditor();

    /**
     * 是否为编辑模式
     */
    boolean isEditMode();

    /**
     * 是否为可视化模式
     */
    boolean isVisualizeMode();
}
