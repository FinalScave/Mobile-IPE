package com.rapid.api.framework.domain.menu;

import com.rapid.api.component.widget.window.Window;
import com.rapid.api.ext.framework.BaseObject;
import com.rapid.framework.action.menu.MenuAnchor;

public abstract class BaseDomainEditMenuAction extends BaseObject implements DomainEditMenuAction {
    @Override
    public String getParentId() {
        return ID_ROOT;
    }

    @Override
    public boolean isEnabled(Window arg) {
        return true;
    }

    @Override
    public MenuAnchor getAnchor() {
        return MenuAnchor.END;
    }
}
