package com.rapid.internal.assembly.common;

import com.rapid.api.framework.common.CommonServiceKeys;
import com.rapid.api.framework.common.startup.StartupService;
import com.rapid.internal.assembly.GlobalServiceAssembler;
import com.rapid.framework.data.Key;

public class StartupServiceAssembler extends GlobalServiceAssembler<StartupService> {
    @Override
    public Key<StartupService> getKey() {
        return CommonServiceKeys.STARTUP;
    }
}
