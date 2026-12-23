package com.rapid.api.project.task;

import android.util.ArrayMap;

import java.util.Map;

/**
 * 基础任务项目
 */
public class DefaultTaskContainer implements TaskContainer {

    private final Map<String, Task> taskMap = new ArrayMap<>();

    @Override
    public Task getTask(String id) {
        return taskMap.get(id);
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T extends Task> T getTask(Class<T> clazz) {
        for (Task task : taskMap.values()) {
            if (clazz == task.getClass()) {
                return (T) task;
            }
        }
        return null;
    }

    @Override
    public void setTasks(Iterable<Task> tasks) {
        taskMap.clear();
        for (Task task : tasks) {
            addTask(task);
        }
    }

    @Override
    public synchronized void addTask(Task task) {
        taskMap.put(task.getId(), task);
    }
}
