package com.rapid.framework.action.menu;

import com.rapid.framework.data.registry.ListRegistry;

public interface MenuRegistry<T> extends ListRegistry<MenuAction<T>> {
    MenuAction<T> getMenuAction(String id);
}