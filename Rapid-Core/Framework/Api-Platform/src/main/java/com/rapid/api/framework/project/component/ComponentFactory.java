package com.rapid.api.framework.project.component;

import com.rapid.api.project.component.Component;

public interface ComponentFactory<T extends Component> {
    T createComponent();
}
