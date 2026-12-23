package com.rapid.extension.impl.activation.common;

import com.rapid.api.framework.common.CommonServiceKeys;
import com.rapid.api.framework.common.interaction.HyperLinkInterceptor;
import com.rapid.api.framework.common.interaction.HyperLinkService;
import com.rapid.extension.impl.activation.ServiceRegistryActivator;
import com.rapid.framework.data.Key;

import org.json.JSONObject;

/**
 * 超链接拦截器扩展点激活器
 */
public class HyperLinkInterceptorActivator extends ServiceRegistryActivator<HyperLinkService, HyperLinkInterceptor> {

    @Override
    public void onInstance(HyperLinkService service, HyperLinkInterceptor instance, JSONObject data) throws Exception {
        service.add(instance);
    }

    @Override
    public Key<HyperLinkService> getServiceKey() {
        return CommonServiceKeys.HYPER_LINK;
    }
}
