package com.rapid.framework.service.menu;

import com.rapid.framework.action.menu.MenuAction;
import com.rapid.framework.service.Service;

import java.util.List;

/**
 * 菜单功能提供器
 * @author Scave
 */
public interface MenuService<M extends MenuAction<?>> extends Service {
    /**
     * 获取菜单动作集
     * @return 菜单动作集
     */
    List<M> getMenuActions();

    /**
     * 获取指定菜单动作
     * @param id ID
     */
    M getMenuAction(String id);

    /**
     * 通过菜单标题取菜单动作
     */
    M getMenuActionByTitle(String title);

    /**
     * 注册菜单动作
     * @param action 菜单动作
     */
    void registerMenuAction(M action);

    /**
     * 在指定ID的菜单项之后注册菜单动作
     * @param action 菜单动作
     * @param targetId 目标ID
     */
    void registerMenuActionAfter(M action, String targetId);

    /**
     * 在指定ID的菜单项之前注册菜单动作
     * @param action 菜单动作
     * @param targetId 目标ID
     */
    void registerMenuActionBefore(M action, String targetId);

    /**
     * 移除菜单动作
     * @param id 菜单动作ID
     */
    void removeMenuAction(String id);
}
