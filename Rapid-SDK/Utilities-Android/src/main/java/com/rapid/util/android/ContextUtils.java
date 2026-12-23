package com.rapid.util.android;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.util.TypedValue;
import android.view.View;

import androidx.annotation.ColorRes;
import androidx.core.content.ContextCompat;

import java.io.IOException;

public final class ContextUtils {

    public static void setBackgroundAttr(View view, int attr) {
        TypedValue typedValue = new TypedValue();
        view.getContext().getTheme().resolveAttribute(attr, typedValue, true);
        if (typedValue.resourceId != 0) {
            view.setBackgroundResource(typedValue.resourceId);
        } else {
            view.setBackgroundColor(typedValue.data);
        }
    }

    public static int getColor(Context context, @ColorRes int color) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            return context.getColor(color);
        } else {
            return context.getResources().getColor(color);
        }
    }

    /**
     * 获取Res资源下的图片
     *
     * @param context 上下文环境
     * @param resId   图片ID
     * @return Drawable对象
     */
    public static Drawable getDrawable(Context context, int resId) {
        return ContextCompat.getDrawable(context, resId);
    }

    /**
     * 获取Assets资源下的图片
     *
     * @param context 上下文环境
     * @param name    文件名
     * @return Drawable对象
     */
    public static Drawable getAssetDrawable(Context context, String name) {
        try {
            return Drawable.createFromStream(context.getAssets().open(name), name);
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
}
