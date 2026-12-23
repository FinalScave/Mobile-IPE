package com.qiplat.develop.page.project.domain.util;

import com.rapid.android.ui.widget.editor.QiCodeEditor;
import com.rapid.api.component.widget.editor.Editor;
import com.rapid.api.component.widget.window.CodeVisualizable;
import com.rapid.api.component.widget.window.Window;

import io.github.rosemoe.sora.widget.CodeEditor;

public final class EditorHelper {

    @SuppressWarnings("unchecked")
    public static <T extends CodeEditor & Window> T tryGetWindowedEditor(Window window) {
        CodeEditor codeEditor = null;
        if (window instanceof CodeEditor) {
            codeEditor = (CodeEditor) window;
        } else if (window instanceof CodeVisualizable) {
            Editor editor = ((CodeVisualizable) window).getEditor();
            if (editor instanceof CodeEditor) {
                codeEditor = (CodeEditor) editor;
            }
        }
        return (T) codeEditor;
    }

    public static QiCodeEditor tryGetQiCodeEditor(Window window) {
        QiCodeEditor codeEditor = null;
        if (window instanceof QiCodeEditor) {
            codeEditor = (QiCodeEditor) window;
        } else if (window instanceof CodeVisualizable) {
            Editor editor = ((CodeVisualizable) window).getEditor();
            if (editor instanceof QiCodeEditor) {
                codeEditor = (QiCodeEditor) editor;
            }
        }
        return codeEditor;
    }
}