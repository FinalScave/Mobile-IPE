package com.rapid.api.project.component.running;

import com.rapid.api.ext.framework.BaseObject;
import com.rapid.api.logging.Logger;
import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectVariant;
import com.rapid.api.project.task.ExecutorResult;
import com.rapid.api.project.task.Task;
import com.rapid.api.project.task.TaskExecutor;
import com.rapid.api.project.task.TaskState;

/**
 * 基于任务的运行配置
 */
public abstract class TaskRunConfiguration extends BaseObject implements RunConfiguration {
    protected TaskState taskState = TaskState.PREPARE;
    protected TaskExecutor executor;

    @Override
    public void prepare(ReadyPresentation presentation) {
        presentation.ready(true);
    }

    @Override
    public void run(ResultPresentation presentation) {
        if (taskState != TaskState.PREPARE) {
            presentation.onFailure();
            return;
        }
        executor = getProject().getTaskExecutor();
        if (executor.isExecuting()) {
            executor.interrupt();
        }
        onStart();
        ProjectVariant variant = getVariant();
        getProject().getLogger().clearAll();
        Project project = getProject();
        project.setVariant(variant);
        Task task = project.getTasks().getTask(getTaskId());
        executor.execute(task, (result, executionTimeMs) -> {
            if (result == ExecutorResult.SUCCESS) {
                presentation.onSuccess();
            } else {
                presentation.onFailure();
            }
            printResult(result);
            onResult(result);
        });
    }

    private void printResult(ExecutorResult result) {
        if (result == ExecutorResult.FAIL) {
            getProject().getLogger().error("构建失败");
        } else if (result == ExecutorResult.SUCCESS) {
            getProject().getLogger().info(executor.getTimeResult());
        }
    }

    public void setTaskState(TaskState state) {
        this.taskState = state;
    }

    public void onStart() {

    }

    public final Logger getLogger() {
        return getProject().getLogger();
    }

    public abstract void onResult(ExecutorResult result);

    public abstract ProjectVariant getVariant();

    public abstract Project getProject();

    public abstract String getTaskId();
}
