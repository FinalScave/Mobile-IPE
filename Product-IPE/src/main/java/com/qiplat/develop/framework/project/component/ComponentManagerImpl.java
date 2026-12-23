package com.qiplat.develop.framework.project.component;

import com.rapid.api.ext.framework.ReducibleListRegistry;
import com.rapid.api.framework.project.component.ComponentFactory;
import com.rapid.api.framework.project.component.ComponentManager;
import com.rapid.api.project.Project;
import com.rapid.api.project.component.Component;

public class ComponentManagerImpl extends ReducibleListRegistry<ComponentFactory<?>> implements ComponentManager {

    @Override
    public void injectToProject(Project project) {
        forEach(componentFactory -> {
            Component component = componentFactory.createComponent();
            project.addComponent(component);
        });
    }
}
