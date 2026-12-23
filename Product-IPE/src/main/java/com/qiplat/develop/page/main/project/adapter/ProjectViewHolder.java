package com.qiplat.develop.page.main.project.adapter;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.view.View;

import androidx.annotation.DrawableRes;

import com.chad.library.adapter.base.viewholder.BaseViewHolder;
import com.qiplat.develop.R;
import com.qiplat.open.ui.module.image.QiRoundImageView;
import com.rapid.api.project.TypeDescription;

import java.io.File;


/**
 * @author haydar
 * @description 项目Holder
 * @date 2020/10/21 12:31 PM
 */
public final class ProjectViewHolder extends BaseViewHolder {
    private Context context;

    public ProjectViewHolder(View view) {
        super(view);
        this.context = view.getContext();
    }

    public void setIcon(File file) {
        QiRoundImageView portraitView = getView(R.id.project_classification_icon);
        portraitView.setImageDrawable(Drawable.createFromPath(file.getAbsolutePath()));
    }

    public void setIcon(@DrawableRes int resId) {
        QiRoundImageView portraitView = getView(R.id.project_classification_icon);
        portraitView.setImageResource(resId);
    }

    public void setIcon(Drawable drawable) {
        QiRoundImageView portraitView = getView(R.id.project_classification_icon);
        portraitView.setImageDrawable(drawable);
    }

    public void setAppName(String name) {
        setText(R.id.app_name, name);
    }

    private String getString(int resId) {
        return context.getString(resId);
    }

    public void setModifiedTime(Long time) {
        String formatStr = context.getString(R.string.desc_project_modify);
        long millis = System.currentTimeMillis();
        long betweenMs = millis - time;
        if (betweenMs > 31536000000L) {
            //大于1年
            formatStr = String.format(
                    formatStr, (betweenMs / 31536000000L) + getString(R.string.desc_project_modify_year));
        } else if (betweenMs > 2592000000L) {
            //大于1月
            formatStr = String.format(
                    formatStr, (betweenMs / 2592000000L) + getString(R.string.desc_project_modify_month));
        } else if (betweenMs > 604800000) {
            //大于1周
            formatStr = String.format(
                    formatStr, (betweenMs / 604800000) + getString(R.string.desc_project_modify_week));
        } else if (betweenMs > 86400000) {
            //大于1天
            formatStr = String.format(
                    formatStr, (betweenMs / 86400000) + getString(R.string.desc_project_modify_day));
        } else if (betweenMs > 3600000) {
            //大于1小时
            formatStr = String.format(
                    formatStr, (betweenMs / 3600000) + getString(R.string.desc_project_modify_hour));
        } else if (betweenMs > 60000) {
            //大于1分钟
            formatStr = String.format(
                    formatStr, (betweenMs / 60000) + getString(R.string.desc_project_modify_minute));
        } else if (betweenMs > 1000) {
            //大于1秒
            formatStr = String.format(
                    formatStr, (betweenMs / 1000) + getString(R.string.desc_project_modify_second));
        } else {
            formatStr = String.format(
                    formatStr, betweenMs + getString(R.string.desc_project_modify_millis));
        }
        setText(R.id.project_edit_last_time, formatStr);
    }

    public final void setExtra(int type) {
        switch (type) {
            case TypeDescription.APPLICATION:
                setImageResource(R.id.project_kind_icon, R.drawable.ic_project_framework_app);
                break;
            case TypeDescription.CONSOLE:
                setImageResource(R.id.project_kind_icon, R.drawable.ic_project_framework_console);
                break;
            case TypeDescription.LIBRARY:
                setImageResource(R.id.project_kind_icon, R.drawable.ic_project_framework_lib);
                break;
        }
    }
}