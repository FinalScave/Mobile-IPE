package com.rapid.framework.action.menu;

import com.rapid.framework.action.AbstractAction;

public abstract class AbstractMenuAction<T> extends AbstractAction implements MenuAction<T> {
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
