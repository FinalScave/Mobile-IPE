package com.rapid.api.framework.project.primary;

import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectManager;
import com.rapid.framework.action.Action2;

/**
 * 打开工程
 */
public interface OpenProjectAction extends Action2<Project, ProjectManager<?>> {
    String KEY_PROJECT_TYPE_ID = "projectTypeId";
    String KEY_PROJECT_PATH = "projectPath";
}
