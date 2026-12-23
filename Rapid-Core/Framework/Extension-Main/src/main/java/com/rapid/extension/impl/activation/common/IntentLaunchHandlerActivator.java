package com.rapid.extension.impl.activation.common;

import com.rapid.api.framework.common.CommonServiceKeys;
import com.rapid.api.framework.common.intent.IntentLaunchHandler;
import com.rapid.api.framework.common.intent.IntentLaunchService;
import com.rapid.extension.impl.activation.ServiceRegistryActivator;
import com.rapid.framework.data.Key;

import org.json.JSONObject;

/**
 * Intent启动导入文件选项扩展点激活器
 */
public class IntentLaunchHandlerActivator
        extends ServiceRegistryActivator<IntentLaunchService, IntentLaunchHandler> {
    @Override
    public void onInstance(IntentLaunchService service, IntentLaunchHandler instance, JSONObject data) throws Exception {
        service.add(instance);
    }

    @Override
    public Key<IntentLaunchService> getServiceKey() {
        return CommonServiceKeys.INTENT_LAUNCH;
    }
}
