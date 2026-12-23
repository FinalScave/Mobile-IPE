package com.qiplat.open.ui.widget.selector.file.adapter;

import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;

import androidx.annotation.DrawableRes;
import androidx.annotation.StringRes;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;

import java.io.File;

public class FileHolder {

    public AppCompatImageView fileIconView;
    public AppCompatTextView fileNameView;

    public void setText(String text) {
        fileNameView.setText(text);
    }

    public void setText(@StringRes int resId) {
        fileNameView.setText(resId);
    }

    public void loadIcon(@DrawableRes int resId) {
        fileIconView.setImageResource(resId);
    }

    public void loadIcon(Drawable drawable) {
        fileIconView.setImageDrawable(drawable);
    }

    public void loadIcon(File file) {
        fileIconView.setImageDrawable(BitmapDrawable.createFromPath(file.getPath()));
    }

}
