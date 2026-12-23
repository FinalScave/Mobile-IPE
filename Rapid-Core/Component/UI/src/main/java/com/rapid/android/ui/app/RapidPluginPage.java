package com.rapid.android.ui.app;

import android.view.View;

import com.rapid.api.ext.plugin.BasePluginPage;

/**
 * 插件窗口类
 * @author Scave
 */
public abstract class RapidPluginPage extends BasePluginPage {

    public final void initialize(View view, String title) {
        ((PluginFormHost) getActivity()).initialize(view, title);
    }

    public final void initialize(View view, String title, View.OnClickListener backListener) {
        ((PluginFormHost) getActivity()).initialize(view, title, backListener);
    }

    public final void setTitle(String title) {
        ((PluginFormHost) getActivity()).setTitle(title);
    }
}
