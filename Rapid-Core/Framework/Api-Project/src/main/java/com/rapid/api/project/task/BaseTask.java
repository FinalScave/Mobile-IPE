package com.rapid.api.project.task;

import com.rapid.api.logging.Logger;
import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectVariant;

import java.io.File;
import java.util.List;

/**
 * 基础Task
 */
public abstract class BaseTask implements Task {
    private DefaultTaskDependency dependency;
    private String intermediatePath;
    private File outputDir;
    private File generatedDir;
    protected Logger logger;
    protected ProjectVariant variant;
    protected TaskState state = TaskState.PREPARE;
    protected boolean interrupted;

    @Override
    public void prepare(Project project, ProjectVariant variant, Logger logger) {
        this.interrupted = false;
        this.variant = variant;
        this.logger = logger;
        File intermediatesDir = project.getChildFile(Project.DIR_BUILD_INTERMEDIATES);
        this.intermediatePath = intermediatesDir.getPath()
                + File.separator + getId() + File.separator + variant.getName();
        File intermediateDir = new File(intermediatePath);
        if (!intermediateDir.exists()) {
            intermediateDir.mkdirs();
        }
        this.outputDir = project.getChildFile(Project.DIR_BUILD_OUTPUTS
                + File.separator + getId() + File.separator + variant.getName());
        this.generatedDir = project.getChildFile(Project.DIR_BUILD_GENERATED
                + File.separator + getId() + File.separator + variant.getName());
    }

    public void setState(TaskState state) {
        this.state = state;
    }

    @Override
    public TaskState getState() {
        return state;
    }

    @Override
    public String getIntermediatePath() {
        return intermediatePath;
    }

    @Override
    public String getIntermediatePath(String name) {
        return intermediatePath + File.separator + name;
    }

    @Override
    public String getOutputPath() {
        if (!outputDir.exists()) {
            outputDir.mkdirs();
        }
        return outputDir.getPath();
    }

    @Override
    public String getOutputPath(String name) {
        return getOutputPath() + File.separator + name;
    }

    @Override
    public File getGeneratedDir() {
        if (generatedDir == null) {
            return null;
        }
        if (!generatedDir.exists()) {
            generatedDir.mkdirs();
        }
        return generatedDir;
    }

    @Override
    public void dependsOn(Task... tasks) {
        if (dependency == null) {
            dependency = new DefaultTaskDependency();
        }
        dependency.add(tasks);
    }

    @Override
    public void dependsOn(List<Task> tasks) {
        if (dependency == null) {
            dependency = new DefaultTaskDependency();
        }
        dependency.addAll(tasks);
    }

    @Override
    public Task getDependencyTask(String id) {
        TaskDependency dependency = getDependency();
        if (dependency == null) {
            return null;
        }
        List<Task> tasks = dependency.getDependencyTasks();
        if (tasks == null) {
            return null;
        }
        for (Task task : tasks) {
            if (task.getId().equals(id)) {
                return task;
            }
            Task dependencyTask = task.getDependencyTask(id);
            if (dependencyTask != null) {
                return dependencyTask;
            }
        }
        return null;
    }

    @Override
    public Task getDependencyTaskByName(String name) {
        TaskDependency dependency = getDependency();
        if (dependency == null) {
            return null;
        }
        List<Task> tasks = dependency.getDependencyTasks();
        if (tasks == null) {
            return null;
        }
        for (Task task : tasks) {
            if (task.getName().equals(name)) {
                return task;
            }
            Task dependencyTask = task.getDependencyTaskByName(name);
            if (dependencyTask != null) {
                return dependencyTask;
            }
        }
        return null;
    }

    @Override
    public TaskDependency getDependency() {
        return dependency;
    }

    @Override
    public void interrupt() {
        this.interrupted = true;
    }
}
