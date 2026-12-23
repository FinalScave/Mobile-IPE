package com.rapid.api.framework;

import android.app.Activity;
import android.content.Context;

import com.rapid.api.component.widget.window.Window;
import com.rapid.api.component.widget.window.Windows;
import com.rapid.api.framework.common.CommonDataKeys;
import com.rapid.api.framework.domain.DomainDataKeys;
import com.rapid.api.framework.project.ProjectDataKeys;
import com.rapid.api.logging.Logger;
import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectManager;
import com.rapid.framework.data.Key;
import com.rapid.framework.data.NonCopyable;

/**
 * 数据键名定义
 */
public interface DataKeys extends NonCopyable {
    /**
     * Application所处上下文
     */
    Key<Context> APPLICATION_CONTEXT = CommonDataKeys.APPLICATION_CONTEXT;

    /**
     * 当前所处上下文
     */
    Key<Activity> ACTIVITY = CommonDataKeys.ACTIVITY;

    /**
     * 日志输出器
     */
    Key<Logger> LOGGER = CommonDataKeys.LOGGER;

    /**
     * 当前活跃的项目
     */
    Key<Project> PROJECT = ProjectDataKeys.PROJECT;

    /**
     * 当前活跃的项目管理器
     */
    Key<ProjectManager<?>> PROJECT_MANAGER = ProjectDataKeys.PROJECT_MANAGER;

    /**
     * 多窗口视图容器
     */
    Key<Windows> WINDOWS = DomainDataKeys.WINDOWS;

    /**
     * 当前编辑器
     */
    Key<Window> WINDOW = DomainDataKeys.WINDOW;
}
