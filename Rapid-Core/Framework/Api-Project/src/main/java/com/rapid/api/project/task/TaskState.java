package com.rapid.api.project.task;

/**
 * 任务状态
 * @author Scave
 */
public enum TaskState {
    /**
     * 没有执行来源
     */
    NO_SOURCE,
    /**
     * 任务目标结果已经为最新，无需再执行
     */
    UP_TO_DATE,
    /**
     * 就绪状态
     */
    PREPARE,
    /**
     * 任务执行成功
     */
    SUCCESS,
    /**
     * 任务执行失败
     */
    FAIL
}
