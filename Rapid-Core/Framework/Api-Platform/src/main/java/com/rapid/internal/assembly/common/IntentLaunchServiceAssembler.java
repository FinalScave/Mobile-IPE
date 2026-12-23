package com.rapid.internal.assembly.common;

import com.rapid.api.framework.common.CommonServiceKeys;
import com.rapid.api.framework.common.intent.IntentLaunchService;
import com.rapid.framework.data.Key;
import com.rapid.internal.assembly.GlobalServiceAssembler;

public class IntentLaunchServiceAssembler extends GlobalServiceAssembler<IntentLaunchService> {
    @Override
    public Key<IntentLaunchService> getKey() {
        return CommonServiceKeys.INTENT_LAUNCH;
    }
}
