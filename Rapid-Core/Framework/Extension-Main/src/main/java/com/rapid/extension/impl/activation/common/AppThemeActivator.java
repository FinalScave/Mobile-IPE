package com.rapid.extension.impl.activation.common;

import com.rapid.api.framework.common.CommonServiceKeys;
import com.rapid.api.framework.common.theme.AppTheme;
import com.rapid.api.framework.common.theme.AppThemeService;
import com.rapid.extension.impl.activation.ServiceRegistryActivator;
import com.rapid.framework.data.Key;

import org.json.JSONObject;

/**
 * App主题扩展点激活器
 */
public class AppThemeActivator extends ServiceRegistryActivator<AppThemeService, AppTheme> {

    @Override
    public void onInstance(AppThemeService service, AppTheme instance, JSONObject data) throws Exception {
        service.addTheme(instance);
    }

    @Override
    public Key<AppThemeService> getServiceKey() {
        return CommonServiceKeys.APP_THEME;
    }
}
