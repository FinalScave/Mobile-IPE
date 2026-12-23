package com.rapid.extension.impl.activation;

import com.rapid.api.Platform;
import com.rapid.framework.action.menu.MenuAction;
import com.rapid.framework.extension.point.BaseJSONActivator;
import com.rapid.framework.program.jvm.PluginWrapper;
import com.rapid.framework.service.menu.MenuService;
import com.rapid.framework.data.Key;
import com.rapid.framework.extension.assembly.Assembly;

import org.json.JSONObject;

public abstract class MenuActivator<M extends MenuAction<?>, S extends MenuService<M>>
        extends BaseJSONActivator {

    @Override
    public void activate(PluginWrapper<?, ?> wrapper, JSONObject data) throws Exception {
        String className = data.getString("class");
        ClassLoader loader = wrapper.getDescriptor().getClassLoader();
        M menuAction = Assembly.createInstance(loader, className);
        assertInstanceNotNull(menuAction, className);
        S service = Platform.getService(getKey());
        service.registerMenuAction(menuAction);
    }

    public abstract Key<S> getKey();
}
