package com.rapid.api.ext.framework;

import com.rapid.framework.action.menu.MenuAction;
import com.rapid.framework.action.menu.MenuAnchor;

public abstract class BaseMenuAction<T> extends BaseObject implements MenuAction<T> {
    @Override
    public String getParentId() {
        return ID_ROOT;
    }

    @Override
    public boolean isEnabled(T arg) {
        return true;
    }

    @Override
    public MenuAnchor getAnchor() {
        return MenuAnchor.END;
    }
}