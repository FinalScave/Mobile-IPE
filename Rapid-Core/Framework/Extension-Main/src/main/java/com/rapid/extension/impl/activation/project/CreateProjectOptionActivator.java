package com.rapid.extension.impl.activation.project;

import com.rapid.api.Platform;
import com.rapid.api.framework.project.ProjectFramework;
import com.rapid.api.framework.project.primary.ProjectCreationOption;
import com.rapid.framework.extension.point.BaseJSONActivator;
import com.rapid.framework.extension.assembly.Assembly;
import com.rapid.framework.program.jvm.PluginWrapper;

import org.json.JSONObject;

public class CreateProjectOptionActivator extends BaseJSONActivator {

    @Override
    public void activate(PluginWrapper<?, ?> wrapper, JSONObject data) throws Exception {
        String className = data.getString("class");
        ClassLoader loader = wrapper.getDescriptor().getClassLoader();
        ProjectCreationOption option = (ProjectCreationOption) Assembly.newObject(loader, className);
        assertInstanceNotNull(option, className);
        ProjectFramework provider = Platform.getProjectFramework();
        provider.addProjectCreationOption(option);
    }
}
