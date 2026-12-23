package com.rapid.api.project.task;

import com.rapid.api.project.ProjectVariant;

/**
 * 任务执行器
 * @author Scave
 */
public interface TaskExecutor {
    /**
     * 设置工程变种版本
     * @param variant 版本
     */
    void setProjectVariant(ProjectVariant variant);

    /**
     * 执行所有任务
     */
    void execute(Task task);

    /**
     * 异步执行
     * @param listener 执行时监听器
     */
    void execute(Task task, OnResultListener listener);

    /**
     * 同步执行所有任务
     */
    ExecutorResult executeSync(Task task);

    /**
     * 是否正在执行
     */
    boolean isExecuting();

    /**
     * 中断执行
     */
    void interrupt();

    /**
     * 获取执行任务的耗时
     * @return 时长
     */
    long getTime();

    /**
     * 获取时间结果
     */
    String getTimeResult();

    /**
     * 设置执行时监听器
     */
    void setOnExecuteListener(OnExecuteListener listener);

    /**
     * 获取Task执行器中用于多线程执行多个任务并同步等待的线程池
     * @return {@link TaskSyncThreadPool}
     */
    TaskSyncThreadPool getSyncThreadPool();

    /**
     * 任务监听器
     */
    interface OnExecuteListener {
        void onStart(Task task);
        void onFinish(Task task);
    }

    /**
     * 结果监听器
     */
    interface OnResultListener {
        /**
         * 是否执行成功
         */
        void onResult(ExecutorResult state, long executionTimeMs);
    }
}
