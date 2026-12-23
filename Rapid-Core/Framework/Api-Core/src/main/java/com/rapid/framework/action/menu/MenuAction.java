package com.rapid.framework.action.menu;

import android.graphics.drawable.Drawable;

import com.rapid.framework.action.Action1;

/**
 * 菜单动作
 * @author Scave
 */
public interface MenuAction<T> extends Action1<T> {
    String ID_ROOT = "ID_ROOT";

    /**
     * 获取菜单所在组
     */
    String getParentId();

    /**
     * 获取菜单动作ID
     */
    String getId();

    /**
     * 获取菜单标题
     * @return 菜单标题
     */
    String getTitle();

    /**
     * 获取菜单标题
     * @return 菜单标题
     */
    Drawable getIcon();

    /**
     * 判断是否可用
     * @return 是否可用
     */
    boolean isEnabled(T arg);

    MenuAnchor getAnchor();
}
