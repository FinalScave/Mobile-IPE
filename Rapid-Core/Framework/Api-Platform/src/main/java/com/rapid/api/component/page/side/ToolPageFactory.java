package com.rapid.api.component.page.side;

import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectManager;

/**
 * 功能页面创建器接口
 */
public interface ToolPageFactory {
    /**
     * 创建工具页面
     */
    ToolPage createToolPage(Project project, ProjectManager<?> projectManager);
}
