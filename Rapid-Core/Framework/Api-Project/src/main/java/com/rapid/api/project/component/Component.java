package com.rapid.api.project.component;

import com.rapid.api.project.Project;
import com.rapid.framework.Disposable;

public interface Component extends Disposable {

    void didOpenProject(Project project);

    void didCloseProject(Project project);

    String getName();
}
