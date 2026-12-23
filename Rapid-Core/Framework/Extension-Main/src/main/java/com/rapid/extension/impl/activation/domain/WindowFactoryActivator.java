package com.rapid.extension.impl.activation.domain;

import com.rapid.api.component.widget.window.WindowFactory;
import com.rapid.api.framework.domain.DomainServiceKeys;
import com.rapid.api.framework.domain.window.WindowService;
import com.rapid.extension.impl.activation.ServiceRegistryActivator;
import com.rapid.framework.data.Key;

import org.json.JSONObject;

/**
 * 编辑器代码菜单启动器
 */
public class WindowFactoryActivator extends ServiceRegistryActivator<WindowService, WindowFactory> {

    @Override
    public void onInstance(WindowService service, WindowFactory instance, JSONObject data) throws Exception {
        String channel = data.getString("channel");
        assertNotNull(channel, "'channel' config not found");
        service.registerWindowFactory(channel, instance);
    }

    @Override
    public Key<WindowService> getServiceKey() {
        return DomainServiceKeys.WINDOW;
    }
}
