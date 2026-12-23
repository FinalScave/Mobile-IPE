package com.qiplat.develop.page.project.create.adapter;

import android.graphics.drawable.Drawable;
import android.view.View;

import androidx.annotation.DrawableRes;

import com.chad.library.adapter.base.viewholder.BaseViewHolder;
import com.qiplat.develop.R;
import com.qiplat.open.ui.module.image.QiImageView;
import com.qiplat.open.ui.module.text.QiTextView;

public final class TemplateHolder extends BaseViewHolder {

    public TemplateHolder(View view) {
        super(view);
    }

    public void setPicture(Drawable drawable) {
        QiImageView pictureView = getView(R.id.item_project_template_picture);
        pictureView.setImageDrawable(drawable);
    }

    public void setPicture(@DrawableRes int resId) {
        QiImageView pictureView = getView(R.id.item_project_template_picture);
        pictureView.setImageResource(resId);
    }

    public void setTitle(String title) {
        QiTextView titleView = getView(R.id.item_project_template_title);
        titleView.setText(title);
    }

}