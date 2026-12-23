package com.rapid.api.project.task.exception;

/**
 * 书契任务执行异常类
 * @author Scave
 */
public class TaskInterruptError extends Exception {

    public TaskInterruptError() {
        super("Task Interrupted!");
    }

    public TaskInterruptError(Exception exception) {
        super(exception);
    }

    public TaskInterruptError(String message) {
        super(message);
    }
}
