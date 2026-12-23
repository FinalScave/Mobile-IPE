package com.rapid.api.component.widget.tree;

import android.graphics.drawable.Drawable;

import androidx.annotation.DrawableRes;

import com.rapid.api.graphics.icon.Icon;

import java.io.File;

public interface TreeItemViewHolder {
    void setText(String text);

    void loadIcon(Icon icon);

    void loadIcon(@DrawableRes int resId);

    void loadIcon(Drawable drawable);

    void loadIcon(File file);

    void hideStateView();

    void showStateView();
}
