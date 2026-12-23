package com.rapid.api.project.task;

import com.rapid.api.logging.Logger;
import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectVariant;
import com.rapid.api.project.task.exception.TaskInterruptError;
import com.rapid.framework.data.HasStringIdAndName;

import java.io.File;
import java.util.List;

/**
 * 任务基础类
 * @author Scave
 */
public interface Task extends HasStringIdAndName {
    /**
     * 获取任务ID
     * 该ID会用于生成任务的输出目录文件名
     */
    @Override
    String getId();

    /**
     * 获取任务名称
     * 显示给用户的名称
     */
    @Override
    String getName();

    /**
     * 准备
     */
    void prepare(Project project, ProjectVariant variant, Logger logger);

    /**
     * 执行任务
     */
    void execute() throws TaskInterruptError;

    /**
     * 获取准任务状态
     */
    TaskState getState();

    /**
     * 中断执行
     */
    void interrupt();

    /**
     * 使当前任务依赖指定任务
     * 即需要执行指定任务再执行本任务
     */
    void dependsOn(Task... tasks);

    /**
     * 使当前任务依赖指定任务
     * 即需要执行指定任务再执行本任务
     */
    void dependsOn(List<Task> tasks);

    /**
     * 获取指定ID的依赖任务
     * @param id ID
     */
    Task getDependencyTask(String id);

    /**
     * 获取指定名称的依赖任务
     * @param name 名称
     */
    Task getDependencyTaskByName(String name);

    /**
     * 任务依赖
     */
    TaskDependency getDependency();

    /**
     * 获取任务生成的中间文件输出路径
     * 该路径由 "工程目录 + build/intermediates/任务ID/variant" 组成
     */
    String getIntermediatePath();

    /**
     * 获取任务生成的中间文件输出路径
     * 该路径由 "工程目录 + build/intermediates/任务ID/variant/name" 组成
     */
    String getIntermediatePath(String name);

    /**
     * 获取任务生成的目标文件输出路径
     * 该路径由 "工程目录 + build/outputs/任务ID/variant" 组成
     */
    String getOutputPath();

    /**
     * 获取任务生成的目标文件输出路径
     * 该路径由 "工程目录 + build/outputs/任务ID/variant/name" 组成
     */
    String getOutputPath(String name);

    /**
     * 获取临时目录
     */
    File getGeneratedDir();
}
