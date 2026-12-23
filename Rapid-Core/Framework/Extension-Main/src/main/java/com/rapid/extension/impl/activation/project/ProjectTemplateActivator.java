package com.rapid.extension.impl.activation.project;

import com.rapid.api.Platform;
import com.rapid.api.framework.project.ProjectFramework;
import com.rapid.api.project.ProjectManager;
import com.rapid.api.project.Template;
import com.rapid.extension.impl.activation.ProjectScopedActivator;
import com.rapid.util.TypeUtils;

import org.json.JSONObject;

public class ProjectTemplateActivator extends ProjectScopedActivator<Template<?>> {

    @Override
    public void onNext(Template<?> instance, String identifier, JSONObject data) throws Exception {
        assertConfigNotNull(identifier, "scope");
        ProjectFramework provider = Platform.getProjectFramework();
        ProjectManager<?> manager = provider.getManager(identifier);
        if (manager != null) {
            manager.addTemplate(TypeUtils.cast(instance));
        }
    }
}
