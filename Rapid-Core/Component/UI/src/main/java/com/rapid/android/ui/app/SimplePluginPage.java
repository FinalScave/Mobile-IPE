package com.rapid.android.ui.app;

import android.view.View;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

import com.rapid.android.ui.R;
import com.rapid.api.ext.plugin.BasePluginPage;

/**
 * 插件窗口类
 * @author Scave
 */
public abstract class SimplePluginPage extends BasePluginPage {

    public final void initialize(View view) {
        setContentView(view);
    }

    public final void setDarkMode(boolean dark) {
        if (dark) {
            getActivity().setTheme(R.style.Theme_AppCompat);
        } else {
            getActivity().setTheme(R.style.Theme_AppCompat_Light);
        }
    }

    public final void setActionBarEnabled(boolean enabled) {
        ActionBar actionBar = ((AppCompatActivity) getActivity()).getSupportActionBar();
        if (actionBar == null) {
            return;
        }
        if (enabled) {
            actionBar.show();
        } else {
            actionBar.hide();
        }
    }
}