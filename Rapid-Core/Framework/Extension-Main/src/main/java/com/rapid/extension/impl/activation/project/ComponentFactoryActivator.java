package com.rapid.extension.impl.activation.project;

import com.rapid.api.framework.project.ProjectServiceKeys;
import com.rapid.api.framework.project.component.ComponentFactory;
import com.rapid.api.framework.project.component.ComponentManager;
import com.rapid.extension.impl.activation.ServiceRegistryActivator;
import com.rapid.framework.data.Key;

import org.json.JSONObject;

public class ComponentFactoryActivator extends ServiceRegistryActivator<ComponentManager, ComponentFactory<?>> {
    @Override
    public void onInstance(ComponentManager service, ComponentFactory<?> instance, JSONObject data) throws Exception {
        service.add(instance);
    }

    @Override
    public Key<ComponentManager> getServiceKey() {
        return ProjectServiceKeys.COMPONENT;
    }
}
