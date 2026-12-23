package com.rapid.api.project.task;

/**
 * 任务状态
 * @author Scave
 */
public enum ExecutorResult {

    /**
     * 执行成功
     */
    SUCCESS,
    /**
     * 取消
     */
    INTERRUPT,
    /**
     * 执行失败
     */
    FAIL
}
