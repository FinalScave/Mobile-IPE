package com.rapid.extension.impl.activation.domain;

import com.rapid.api.framework.domain.DomainServiceKeys;
import com.rapid.api.framework.domain.menu.DomainMenuAction;
import com.rapid.api.framework.domain.menu.DomainMenuService;
import com.rapid.extension.impl.activation.MenuActivator;
import com.rapid.framework.data.Key;

/**
 * 代码菜单启动器
 */
public class DomainMenuActivator extends MenuActivator<DomainMenuAction, DomainMenuService> {

    @Override
    public Key<DomainMenuService> getKey() {
        return DomainServiceKeys.MENU;
    }
}
