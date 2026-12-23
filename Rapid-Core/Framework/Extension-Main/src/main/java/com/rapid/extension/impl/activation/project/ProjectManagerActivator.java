package com.rapid.extension.impl.activation.project;

import com.rapid.api.Platform;
import com.rapid.api.framework.project.ProjectFramework;
import com.rapid.api.project.ProjectManager;
import com.rapid.framework.extension.point.BaseJSONActivator;
import com.rapid.framework.extension.assembly.Assembly;
import com.rapid.framework.program.jvm.PluginWrapper;

import org.json.JSONObject;

import java.util.Iterator;

public class ProjectManagerActivator extends BaseJSONActivator {

    @Override
    public void activate(PluginWrapper<?, ?> wrapper, JSONObject data) throws Exception {
        String className = null;
        Iterator<String> keys = data.keys();
        while (keys.hasNext()) {
            String key = keys.next();
            if ("class".equalsIgnoreCase(key)) {
                className = data.getString(key);
            }
        }
        assertConfigNotNull(className, "class");
        ClassLoader loader = wrapper.getDescriptor().getClassLoader();
        ProjectManager<?> manager = (ProjectManager<?>) Assembly.newObject(loader, className);
        assertInstanceNotNull(manager, className);
        ProjectFramework provider = Platform.getProjectFramework();
        provider.registerManager(manager);
    }
}
