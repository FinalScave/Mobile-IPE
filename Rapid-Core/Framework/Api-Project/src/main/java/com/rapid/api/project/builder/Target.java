package com.rapid.api.project.builder;

import com.rapid.api.project.task.TaskContainer;

import java.util.List;

/**
 * 制品对象接口
 */
public interface Target {
    /**
     * 制品对象ID
     */
    String getId();

    /**
     * 获取子制品
     * @param targetClass 子制品类型
     */
    <T extends Target> T getSubTarget(Class<T> targetClass);

    /**
     * 获取子制品
     * @param targetId 子制品ID
     */
    Target getSubTarget(String targetId);

    /**
     * 获取所有子制品
     */
    List<? extends Target> getSubTargets();

    /**
     * 获取当前制品的任务集
     */
    TaskContainer getTasks();
}
