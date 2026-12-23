package com.rapid.internal.assembly.common;

import com.rapid.api.framework.common.CommonServiceKeys;
import com.rapid.api.framework.common.icon.IconService;
import com.rapid.internal.assembly.GlobalServiceAssembler;
import com.rapid.framework.data.Key;

public class IconServiceAssembler extends GlobalServiceAssembler<IconService> {
    @Override
    public Key<IconService> getKey() {
        return CommonServiceKeys.ICON;
    }
}
