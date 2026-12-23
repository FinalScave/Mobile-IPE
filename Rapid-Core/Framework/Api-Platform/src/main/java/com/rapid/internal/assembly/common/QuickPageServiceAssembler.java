package com.rapid.internal.assembly.common;

import com.rapid.api.framework.common.CommonServiceKeys;
import com.rapid.api.framework.common.quick.QuickPageService;
import com.rapid.internal.assembly.GlobalServiceAssembler;
import com.rapid.framework.data.Key;

public class QuickPageServiceAssembler extends GlobalServiceAssembler<QuickPageService> {
    @Override
    public Key<QuickPageService> getKey() {
        return CommonServiceKeys.QUICK_PAGE;
    }
}
