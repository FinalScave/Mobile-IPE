package com.rapid.internal.assembly.common;

import com.rapid.api.framework.common.CommonServiceKeys;
import com.rapid.api.framework.common.permission.PermissionService;
import com.rapid.internal.assembly.GlobalServiceAssembler;
import com.rapid.framework.data.Key;

public class PermissionServiceAssembler extends GlobalServiceAssembler<PermissionService> {
    @Override
    public Key<PermissionService> getKey() {
        return CommonServiceKeys.PERMISSION;
    }
}
