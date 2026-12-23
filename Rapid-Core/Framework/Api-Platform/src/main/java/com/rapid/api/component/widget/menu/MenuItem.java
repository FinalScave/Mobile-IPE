package com.rapid.api.component.widget.menu;

import android.graphics.drawable.Drawable;

/**
 * 书契菜单项/简单列表项
 * @author Scave
 */
public interface MenuItem {
    /**
     * 获取菜单项/简单列表项的ID
     * @return ID
     */
    String getId();

    /**
     * 获取菜单项/简单列表项的标题
     * @return 标题
     */
    String getTitle();

    /**
     * 获取菜单项/简单列表项的图标
     * @return Drawable对象
     */
    Drawable getIcon();

    /**
     * 获取菜单项/简单列表项是否可用
     * @return 可用返回真，否则假
     */
    boolean isEnabled();
}
