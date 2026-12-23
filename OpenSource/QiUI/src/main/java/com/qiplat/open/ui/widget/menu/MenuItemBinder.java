package com.qiplat.open.ui.widget.menu;

import android.content.Context;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;

/**
 * 书契PopupMenu菜单项绑定器
 * @author Scave
 */
public interface MenuItemBinder {
    /**
     * 获取菜单项根视图
     * @param context 当前所处上下文环境
     * @return View对象
     */
    View getRootView(@NonNull Context context);

    /**
     * 获取菜单标题文本控件
     * @return TextView实例
     */
    TextView getTitleView();

    /**
     * 获取菜单图标控件
     * @return ImageView实例
     */
    ImageView getIconView();

    /**
     * 如果图标控件外部还有布局嵌套，需返回外部嵌套控件
     * 否则在纯文本菜单项时无法隐藏图标项
     * 如果不存在外部布局嵌套，直接返回ImageView即可
     * @return View实例
     */
    View getIconRootView();

    /**
     * 绑定item时会调用该方法
     * @param item 当前菜单项
     * @param contentView 当前项布局
     */
    void onBindItem(QiMenuItem item, View contentView);
}
