package com.rapid.android.ui.app;

import android.os.Bundle;
import android.view.View;

import com.rapid.android.ui.widget.editor.QiCodeEditor;

/**
 * 插件代码窗口基础类封装
 */
public abstract class CodePluginPage extends RapidPluginPage {
    protected QiCodeEditor editor;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        this.editor = new QiCodeEditor(getActivity());
        editor.setTheme(getEditorThemeService().getTheme());
        initialize(editor, "编辑");
    }
}
