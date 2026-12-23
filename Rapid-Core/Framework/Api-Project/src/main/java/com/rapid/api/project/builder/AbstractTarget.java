package com.rapid.api.project.builder;

import com.rapid.api.project.task.DefaultTaskContainer;
import com.rapid.api.project.task.TaskContainer;
import com.rapid.util.text.StringUtils;

import java.util.ArrayList;
import java.util.List;

public abstract class AbstractTarget implements Target {
    protected List<Target> subTargets = new ArrayList<>();
    protected TaskContainer taskContainer = new DefaultTaskContainer();

    @SuppressWarnings("unchecked")
    @Override
    public <T extends Target> T getSubTarget(Class<T> targetClass) {
        for (Target subTarget : subTargets) {
            if (subTarget.getClass() == targetClass) {
                return (T) subTarget;
            }
        }
        return null;
    }

    @Override
    public Target getSubTarget(String targetId) {
        for (Target subTarget : subTargets) {
            if (StringUtils.isEqualIgnoreCase(subTarget.getId(), targetId)) {
                return subTarget;
            }
        }
        return null;
    }

    @Override
    public List<? extends Target> getSubTargets() {
        return subTargets;
    }

    @Override
    public TaskContainer getTasks() {
        return taskContainer;
    }

    protected void addSubTarget(Target target) {
        subTargets.add(target);
    }
}
