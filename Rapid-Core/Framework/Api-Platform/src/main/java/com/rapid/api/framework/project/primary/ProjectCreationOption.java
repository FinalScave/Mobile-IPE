package com.rapid.api.framework.project.primary;

/**
 * 创建工程的选项接口
 */
public interface ProjectCreationOption {
    /**
     * 获取创建工程方式的名称
     * @return 名称
     */
    String getName();

    /**
     * 执行创建工程操作
     */
    void gotoCreateProject();
}
