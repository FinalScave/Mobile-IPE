package com.rapid.internal.assembly.domain;

import com.rapid.api.framework.domain.DomainServiceKeys;
import com.rapid.api.framework.domain.page.DomainPageService;
import com.rapid.framework.data.Key;
import com.rapid.internal.assembly.GlobalServiceAssembler;

public class DomainPageServiceAssembler extends GlobalServiceAssembler<DomainPageService> {

    @Override
    public Key<DomainPageService> getKey() {
        return DomainServiceKeys.PAGE;
    }
}
