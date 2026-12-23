package com.rapid.extension.impl.activation.domain;

import com.rapid.api.framework.domain.DomainServiceKeys;
import com.rapid.api.framework.domain.menu.DomainEditMenuAction;
import com.rapid.api.framework.domain.menu.DomainEditMenuService;
import com.rapid.api.framework.domain.menu.DomainMenuAction;
import com.rapid.api.framework.domain.menu.DomainMenuService;
import com.rapid.extension.impl.activation.MenuActivator;
import com.rapid.framework.data.Key;

/**
 * Domain界面窗口编辑菜单启动器
 */
public class DomainEditMenuActivator extends MenuActivator<DomainEditMenuAction, DomainEditMenuService> {

    @Override
    public Key<DomainEditMenuService> getKey() {
        return DomainServiceKeys.EDIT_MENU;
    }
}
