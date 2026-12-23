package com.qiplat.open.ui.widget.selector.file;

import android.content.Context;
import android.graphics.drawable.Drawable;

import androidx.core.content.ContextCompat;

import com.qiplat.open.ui.R;

public class DefaultIconProvider implements IconProvider {
    private final Context context;

    public DefaultIconProvider(Context context) {
        this.context = context;
    }

    @Override
    public Drawable getControlUpwardIcon() {
        return ContextCompat.getDrawable(context, R.drawable.ic_file_selector_upward);
    }

    @Override
    public Drawable getControlActionIcon() {
        return ContextCompat.getDrawable(context, R.drawable.ic_file_selector_menu);
    }

    @Override
    public Drawable getDefaultFileIcon() {
        return ContextCompat.getDrawable(context, R.drawable.ic_file_unknown);
    }

    @Override
    public Drawable getDefaultDirectoryIcon() {
        return ContextCompat.getDrawable(context, R.drawable.ic_directory);
    }

    @Override
    public Drawable provideIcon(FileItem fileItem) {
        return null;
    }
}
