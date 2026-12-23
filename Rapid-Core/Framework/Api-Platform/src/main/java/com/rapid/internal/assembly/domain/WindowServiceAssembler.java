package com.rapid.internal.assembly.domain;

import com.rapid.api.framework.domain.DomainServiceKeys;
import com.rapid.api.framework.domain.window.WindowService;
import com.rapid.framework.data.Key;
import com.rapid.internal.assembly.GlobalServiceAssembler;

public class WindowServiceAssembler extends GlobalServiceAssembler<WindowService> {
    @Override
    public Key<WindowService> getKey() {
        return DomainServiceKeys.WINDOW;
    }
}
