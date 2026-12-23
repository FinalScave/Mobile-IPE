package com.rapid.api.project.component;

import com.rapid.api.project.Project;

public abstract class BaseComponent implements Component {
    @Override
    public void dispose() {

    }

    @Override
    public void didOpenProject(Project project) {

    }

    @Override
    public void didCloseProject(Project project) {

    }

    @Override
    public String getName() {
        return getClass().getSimpleName();
    }
}
