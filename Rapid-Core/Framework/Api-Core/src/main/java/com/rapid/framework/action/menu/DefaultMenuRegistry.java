package com.rapid.framework.action.menu;

import com.rapid.framework.data.registry.DefaultListRegistry;

public class DefaultMenuRegistry<T> extends DefaultListRegistry<MenuAction<T>> implements MenuRegistry<T> {
    @Override
    public MenuAction<T> getMenuAction(String id) {
        return findIf(menuAction -> menuAction.getId().equals(id));
    }
}
