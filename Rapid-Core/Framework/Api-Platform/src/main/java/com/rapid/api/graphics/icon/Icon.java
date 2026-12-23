package com.rapid.api.graphics.icon;

import android.graphics.drawable.Drawable;

/**
 * 图标接口
 */
public interface Icon {
    /**
     * 获取Drawable对象
     */
    Drawable getDrawable();

    /**
     * 获取一个新的Drawable对象
     */
    Drawable newDrawable();
}