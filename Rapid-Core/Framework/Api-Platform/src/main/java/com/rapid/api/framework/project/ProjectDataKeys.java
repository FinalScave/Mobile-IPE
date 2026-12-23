package com.rapid.api.framework.project;

import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectManager;
import com.rapid.framework.data.Key;
import com.rapid.util.TypeUtils;

/**
 * 工程相关数据键名定义
 */
public interface ProjectDataKeys {
    /**
     * 当前活跃的项目
     */
    Key<Project> PROJECT = new Key<>(Project.class);
    /**
     * 当前活跃的项目管理器
     */
    Key<ProjectManager<?>> PROJECT_MANAGER = new Key<>(TypeUtils.cast(ProjectManager.class));
}
