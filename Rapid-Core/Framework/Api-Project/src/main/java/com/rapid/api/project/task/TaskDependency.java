package com.rapid.api.project.task;

import java.util.List;

/**
 * 任务依赖
 */
public interface TaskDependency {

    /**
     * 获取该任务所依赖的任务
     */
    List<Task> getDependencyTasks();

    /**
     * 判断Task依赖是否为空
     */
    boolean isEmpty();
}
