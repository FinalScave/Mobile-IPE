package com.rapid.api.project;

import com.rapid.api.project.component.running.RunConfiguration;
import com.rapid.api.project.component.running.RunManager;

public abstract class CodeProject extends BaseProject {
    public CodeProject() {
        addComponent(new RunManager());
    }

    public void addRunConfiguration(RunConfiguration newConfig) {
        getComponent(RunManager.class).addRunConfiguration(newConfig);
    }
}
