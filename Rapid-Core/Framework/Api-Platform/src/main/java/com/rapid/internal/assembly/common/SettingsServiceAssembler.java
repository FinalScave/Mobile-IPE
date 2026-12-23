package com.rapid.internal.assembly.common;

import com.rapid.api.framework.common.CommonServiceKeys;
import com.rapid.api.framework.common.setting.SettingsService;
import com.rapid.framework.data.Key;
import com.rapid.internal.assembly.GlobalServiceAssembler;

public class SettingsServiceAssembler extends GlobalServiceAssembler<SettingsService> {

    @Override
    public Key<SettingsService> getKey() {
        return CommonServiceKeys.SETTINGS;
    }
}
