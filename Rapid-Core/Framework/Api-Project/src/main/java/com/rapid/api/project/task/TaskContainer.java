package com.rapid.api.project.task;

public interface TaskContainer {
    /**
     * 通过ID获取指定任务
     *
     * @param id ID
     */
    Task getTask(String id);

    /**
     * 通过任务class获取当前工程的Task实例
     *
     * @param clazz 任务的class类型
     */
    <T extends Task> T getTask(Class<T> clazz);

    /**
     * 注册任务
     */
    void setTasks(Iterable<Task> tasks);

    /**
     * 注册任务
     */
    void addTask(Task task);
}
