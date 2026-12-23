package com.rapid.internal.assembly.domain;

import com.rapid.api.framework.domain.DomainServiceKeys;
import com.rapid.api.framework.domain.window.TabMenuService;
import com.rapid.framework.data.Key;
import com.rapid.internal.assembly.GlobalServiceAssembler;

public class TabMenuServiceAssembler extends GlobalServiceAssembler<TabMenuService> {

    @Override
    public Key<TabMenuService> getKey() {
        return DomainServiceKeys.TAB_MENU;
    }
}
