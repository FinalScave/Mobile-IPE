package com.rapid.internal.assembly.domain;

import com.rapid.api.framework.domain.DomainServiceKeys;
import com.rapid.api.framework.domain.menu.DomainMenuService;
import com.rapid.internal.assembly.GlobalServiceAssembler;
import com.rapid.framework.data.Key;

public class DomainMenuServiceAssembler extends GlobalServiceAssembler<DomainMenuService> {
    @Override
    public Key<DomainMenuService> getKey() {
        return DomainServiceKeys.MENU;
    }
}
