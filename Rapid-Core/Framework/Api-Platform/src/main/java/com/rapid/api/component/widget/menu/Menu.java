package com.rapid.api.component.widget.menu;

import java.util.List;

/**
 * 书契菜单基础类
 *
 * @author Scave
 */
public interface Menu {

    /**
     * 显示菜单
     */
    void show();

    /**
     * 设置菜单布局
     * @param itemBinder 菜单项布局绑定器
     */
    void setMenuItemLayout(MenuItemBinder itemBinder);

    /**
     * 添加菜单项
     *
     * @param item 菜单项
     * @return 返回菜单对象
     */
    Menu addMenuItem(MenuItem item);

    /**
     * 设置菜单项
     *
     * @param items 菜单项列表
     * @return 返回当前对象
     */
    Menu setMenuItems(List<? extends MenuItem> items);

    /**
     * 设置菜单项
     *
     * @param items 菜单项数组
     * @return 返回当前对象
     */
    Menu setMenuItems(MenuItem[] items);

    /**
     * 移除菜单项
     *
     * @param index 菜单项索引
     */
    void removeMenuItem(int index);

    /**
     * 获取所有菜单项
     */
    Iterable<MenuItem> getMenuItems();

    /**
     * 获取指定索引菜单项
     *
     * @param index 菜单项索引
     * @return 菜单项实例
     */
    MenuItem getMenuItem(int index);

    /**
     * 设置菜单点击事件
     * @param listener listener
     */
    Menu setOnMenuItemClickListener(OnMenuItemClickListener listener);

    /**
     * 菜单单击事件监听器
     */
    interface OnMenuItemClickListener {
        /**
         * 菜单被单击时触发该事件
         *
         * @param item  菜单项
         */
        void onMenuItemClick(MenuItem item);
    }
}
