package com.rapid.api.framework.project.component;

import com.rapid.api.project.Project;
import com.rapid.framework.data.registry.ListRegistry;
import com.rapid.framework.service.Service;

public interface ComponentManager extends Service, ListRegistry<ComponentFactory<?>> {
    void injectToProject(Project project);
}
