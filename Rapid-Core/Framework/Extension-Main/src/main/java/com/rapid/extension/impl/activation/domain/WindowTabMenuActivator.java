package com.rapid.extension.impl.activation.domain;

import com.rapid.api.framework.domain.DomainServiceKeys;
import com.rapid.api.framework.domain.window.TabMenuAction;
import com.rapid.api.framework.domain.window.TabMenuService;
import com.rapid.extension.impl.activation.MenuActivator;
import com.rapid.framework.data.Key;

/**
 * 多窗口Tab栏菜单激活器
 */
public class WindowTabMenuActivator extends MenuActivator<TabMenuAction, TabMenuService> {

    @Override
    public Key<TabMenuService> getKey() {
        return DomainServiceKeys.TAB_MENU;
    }
}
