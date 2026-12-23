package com.rapid.internal.assembly.domain;

import com.rapid.api.framework.domain.DomainServiceKeys;
import com.rapid.api.framework.domain.menu.DomainEditMenuService;
import com.rapid.framework.data.Key;
import com.rapid.internal.assembly.GlobalServiceAssembler;

public class DomainEditMenuServiceAssembler extends GlobalServiceAssembler<DomainEditMenuService> {
    @Override
    public Key<DomainEditMenuService> getKey() {
        return DomainServiceKeys.EDIT_MENU;
    }
}
