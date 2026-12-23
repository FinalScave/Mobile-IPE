package com.rapid.extension.impl.activation.common;

import com.rapid.api.framework.common.CommonServiceKeys;
import com.rapid.api.framework.common.setting.SettingsBuilder;
import com.rapid.api.framework.common.setting.SettingsService;
import com.rapid.extension.impl.activation.ServiceRegistryActivator;
import com.rapid.framework.data.Key;

import org.json.JSONObject;

/**
 * 设置项构建器扩展点激活器
 */
public class SettingsBuilderActivator extends ServiceRegistryActivator<SettingsService, SettingsBuilder> {

    @Override
    public void onInstance(SettingsService service, SettingsBuilder instance, JSONObject data) throws Exception {
        service.add(instance);
    }

    @Override
    public Key<SettingsService> getServiceKey() {
        return CommonServiceKeys.SETTINGS;
    }
}
