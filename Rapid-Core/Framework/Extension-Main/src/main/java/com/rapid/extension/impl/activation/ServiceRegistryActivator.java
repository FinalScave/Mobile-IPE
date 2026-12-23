package com.rapid.extension.impl.activation;

import com.rapid.api.Platform;
import com.rapid.framework.data.Key;
import com.rapid.framework.extension.assembly.Assembly;
import com.rapid.framework.extension.point.BaseJSONActivator;
import com.rapid.framework.program.jvm.PluginWrapper;
import com.rapid.framework.service.Service;

import org.json.JSONObject;

public abstract class ServiceRegistryActivator<S extends Service, T> extends BaseJSONActivator {

    @Override
    public void activate(PluginWrapper<?, ?> wrapper, JSONObject data) throws Exception {
        String className = data.getString("class");
        assertConfigNotNull(className, "class");
        ClassLoader loader = wrapper.getDescriptor().getClassLoader();
        T instance = Assembly.createInstance(loader, className);
        assertInstanceNotNull(instance, className);
        S service = Platform.getService(getServiceKey());
        onInstance(service, instance, data);
    }

    public abstract void onInstance(S service, T instance, JSONObject data) throws Exception;

    public abstract Key<S> getServiceKey();
}
