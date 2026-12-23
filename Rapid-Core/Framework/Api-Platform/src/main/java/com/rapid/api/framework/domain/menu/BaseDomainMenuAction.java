package com.rapid.api.framework.domain.menu;

import com.rapid.api.ext.framework.BaseObject;
import com.rapid.framework.data.DataHolder;
import com.rapid.framework.action.menu.MenuAnchor;

public abstract class BaseDomainMenuAction extends BaseObject implements DomainMenuAction {
    @Override
    public String getParentId() {
        return ID_ROOT;
    }

    @Override
    public boolean isEnabled(DataHolder arg) {
        return true;
    }

    @Override
    public MenuAnchor getAnchor() {
        return MenuAnchor.END;
    }
}
