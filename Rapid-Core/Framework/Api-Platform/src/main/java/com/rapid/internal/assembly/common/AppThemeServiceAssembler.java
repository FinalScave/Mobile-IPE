package com.rapid.internal.assembly.common;

import com.rapid.api.framework.common.CommonServiceKeys;
import com.rapid.api.framework.common.theme.AppThemeService;
import com.rapid.internal.assembly.GlobalServiceAssembler;
import com.rapid.framework.data.Key;

public class AppThemeServiceAssembler extends GlobalServiceAssembler<AppThemeService> {
    @Override
    public Key<AppThemeService> getKey() {
        return CommonServiceKeys.APP_THEME;
    }
}
