package com.rapid.android.ui.widget.tree;

import android.graphics.drawable.Drawable;
import android.view.View;

import androidx.annotation.DrawableRes;

import com.rapid.android.ui.widget.image.RapidImageView;
import com.rapid.api.component.widget.tree.TreeItemViewHolder;
import com.rapid.api.graphics.icon.Icon;
import com.qiplat.open.ui.module.text.QiTextView;

import java.io.File;

public class ProjectTreeViewHolder implements TreeItemViewHolder {

    public RapidImageView stateIconView;
    public RapidImageView fileIconView;
    public QiTextView fileNameView;

    @Override
    public void setText(String text) {
        fileNameView.setText(text);
    }

    @Override
    public void loadIcon(Icon icon) {
        fileIconView.setImageIcon(icon);
    }

    @Override
    public void loadIcon(@DrawableRes int resId) {
        fileIconView.setImageResource(resId);
    }

    @Override
    public void loadIcon(Drawable drawable) {
        fileIconView.setImageDrawable(drawable);
    }

    @Override
    public void loadIcon(File file) {
        fileIconView.setImageDrawable(Drawable.createFromPath(file.getPath()));
    }

    @Override
    public void hideStateView() {
        stateIconView.setVisibility(View.INVISIBLE);
    }

    @Override
    public void showStateView() {
        stateIconView.setVisibility(View.VISIBLE);
    }

}
