package com.rapid.api.project;

import com.rapid.api.logging.DelegateLogger;
import com.rapid.api.logging.Logger;
import com.rapid.api.project.component.DefaultComponentIntegrator;
import com.rapid.api.project.task.DefaultTaskContainer;
import com.rapid.api.project.task.DefaultTaskExecutor;
import com.rapid.api.project.task.Task;
import com.rapid.api.project.task.TaskContainer;
import com.rapid.api.project.task.TaskExecutor;

import java.io.File;
import java.io.IOException;

/**
 * 通用工程基础抽象类
 *
 * @author Scave
 */
public abstract class BaseProject extends DefaultComponentIntegrator implements Project {

    protected File projectDir;
    protected ProjectVariant variant = ProjectVariant.UNDEFINED;
    protected TaskContainer taskContainer = new DefaultTaskContainer();
    protected Logger logger = new DelegateLogger();
    protected TaskExecutor taskExecutor;

    public BaseProject() {
    }

    @Override
    public void prepare() {

    }

    @Override
    public TaskContainer getTasks() {
        return taskContainer;
    }

    @Override
    public TaskExecutor getTaskExecutor() {
        if (taskExecutor == null) {
            taskExecutor = new DefaultTaskExecutor(this, logger);
            taskExecutor.setProjectVariant(variant);
        }
        return taskExecutor;
    }

    public void addTask(Task task) {
        getTasks().addTask(task);
    }

    public void setTasks(Iterable<Task> tasks) {
        taskContainer.setTasks(tasks);
    }

    @Override
    public ProjectVariant getVariant() {
        return variant;
    }

    @Override
    public void setVariant(ProjectVariant variant) {
        this.variant = variant;
        if (taskExecutor != null) {
            taskExecutor.setProjectVariant(variant);
        }
    }

    @Override
    public Logger getLogger() {
        return logger;
    }

    @Override
    public void setLogger(Logger logger) {
        this.logger = logger;
    }

    @Override
    public String getName() {
        return projectDir.getName();
    }

    @Override
    public final void setProjectDir(File projectDir) {
        if (this.projectDir != null) {
            throw new IllegalStateException("projectDir has been set for the second time");
        }
        this.projectDir = projectDir;
    }

    @Override
    public File getProjectDir() {
        return projectDir;
    }

    @Override
    public File getChildFile(String name) {
        return new File(projectDir, name);
    }

    @Override
    public File getChildFile(String name, boolean autoCreate) throws IOException {
        File file = getChildFile(name);
        if (autoCreate && !file.exists()) {
            file.createNewFile();
        }
        return file;
    }

    @Override
    public String relativePath(String path) {
        String projectDirPath = projectDir.getPath();
        return path.substring(projectDirPath.length() + 1);
    }

    @Override
    public long lastModified() {
        return projectDir.lastModified();
    }

    @Override
    public boolean setLastModified(long time) {
        return projectDir.setLastModified(time);
    }

    @Override
    public void recycle() {
        super.dispose();
    }
}