package com.rapid.api.project;

import com.rapid.api.logging.Logger;
import com.rapid.api.project.component.ComponentIntegrator;
import com.rapid.api.project.task.TaskContainer;
import com.rapid.api.project.task.TaskExecutor;

import java.io.File;
import java.io.IOException;

/**
 * 项目基础接口
 */
public interface Project extends ComponentIntegrator {

    String NAME = "name";
    String KIND = "kind";
    String TYPE = "type";
    String TYPE_ID = "typeId";
    String DIR_BUILD = "build";
    String DIR_BUILD_INTERMEDIATES = DIR_BUILD + File.separator + "intermediates";
    String DIR_BUILD_OUTPUTS = DIR_BUILD + File.separator + "outputs";
    String DIR_BUILD_GENERATED = DIR_BUILD + File.separator + "generated";
    String DIR_CACHE = ".cache";
    String FILE_WINDOW_STATES_NAME = "windows.json";
    String FILE_CACHE_WINDOW_STATES = DIR_CACHE + File.separator + FILE_WINDOW_STATES_NAME;
    String FILE_CONFIG_RUN_NAME = "configs-run.json";
    String FILE_CACHE_CONFIG_RUN = DIR_CACHE + File.separator + FILE_CONFIG_RUN_NAME;
    String FILE_CONFIG_GIT_NAME = "configs-git.json";
    String FILE_CACHE_CONFIG_GIT = DIR_CACHE + File.separator + FILE_CONFIG_GIT_NAME;
    String FILE_PROPERTY = "project.json";
    String FILE_PERSISTENCE_STORAGE = "workspace.json";

    void setProjectDir(File projectDir);

    /**
     * 获取工程目录
     */
    File getProjectDir();

    /**
     * 获取子文件
     *
     * @param name 文件名
     */
    File getChildFile(String name);

    /**
     * 获取子文件
     *
     * @param name 文件名
     */
    File getChildFile(String name, boolean autoCreate) throws IOException;

    /**
     * 获取相对路径
     */
    String relativePath(String path);

    /**
     * 获取工程名称
     */
    String getName();

    /**
     * 准备
     */
    void prepare();

    /**
     * 获取工程的Task容器
     *
     * @return TaskContainer实例
     */
    TaskContainer getTasks();

    /**
     * 获取工程的Task执行器对象，用于执行工程中指定的Task
     *
     * @return TaskExecutor实例
     */
    TaskExecutor getTaskExecutor();

    /**
     * 获取工程变种版本
     */
    ProjectVariant getVariant();

    /**
     * 设置工程变种版本
     */
    void setVariant(ProjectVariant variant);

    /**
     * 获取工程的Logger
     */
    Logger getLogger();

    /**
     * 设置工程Logger
     */
    void setLogger(Logger logger);

    /**
     * 获取工程修改时间
     *
     * @return 工程
     */
    long lastModified();

    /**
     * 设置最后一次修改时间
     */
    boolean setLastModified(long time);

    /**
     * 回收
     */
    void recycle();

    /**
     * 工程创建监听器
     */
    interface OnProjectCreateListener {
        /**
         * 工程创建成功
         */
        void onSuccess();

        /**
         * 创建失败
         *
         * @param msg 失败信息
         */
        void onFail(String msg);
    }
}
