package com.rapid.api.project.task;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class DefaultTaskDependency implements TaskDependency {
    private List<Task> dependencies = new ArrayList<>();

    public void add(Task task) {
        dependencies.add(task);
    }

    public void add(Task... tasks) {
        Collections.addAll(dependencies, tasks);
    }

    public void addAll(List<Task> tasks) {
        dependencies.addAll(tasks);
    }

    @Override
    public List<Task> getDependencyTasks() {
        return dependencies;
    }

    @Override
    public boolean isEmpty() {
        return dependencies == null || dependencies.isEmpty();
    }
}
