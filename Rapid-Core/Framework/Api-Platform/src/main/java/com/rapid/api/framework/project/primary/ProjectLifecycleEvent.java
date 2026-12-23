package com.rapid.api.framework.project.primary;

import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectManager;
import com.rapid.framework.event.Event;

/**
 * 打开工程时事件
 */
public interface ProjectLifecycleEvent extends Event {
    /**
     * 工程被打开
     * @param project 工程对象
     * @param manager 工程管理器对象
     */
    void beforeLoadingProject(Project project, ProjectManager<?> manager);

    /**
     * 工程被打开
     * @param project 工程对象
     * @param manager 工程管理器对象
     */
    void afterLoadingProject(Project project, ProjectManager<?> manager);

    /**
     * 工程被打开
     * @param project 工程对象
     * @param manager 工程管理器对象
     */
    void onCloseProject(Project project, ProjectManager<?> manager);
}
