package com.rapid.extension.impl.activation.domain;

import com.rapid.api.component.page.side.ToolPageFactory;
import com.rapid.api.framework.domain.DomainServiceKeys;
import com.rapid.api.framework.domain.page.DomainPageService;
import com.rapid.extension.impl.activation.ServiceRegistryActivator;
import com.rapid.framework.data.Key;

import org.json.JSONObject;

/**
 * 编辑器代码菜单启动器
 */

public class ToolPageFactoryActivator extends ServiceRegistryActivator<DomainPageService, ToolPageFactory> {
    @Override
    public void onInstance(DomainPageService service, ToolPageFactory instance, JSONObject data) throws Exception {
        service.registerToolPageFactory(instance);
    }

    @Override
    public Key<DomainPageService> getServiceKey() {
        return DomainServiceKeys.PAGE;
    }
}
