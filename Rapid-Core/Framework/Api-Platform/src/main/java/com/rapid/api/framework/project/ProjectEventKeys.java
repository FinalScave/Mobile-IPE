package com.rapid.api.framework.project;

import com.rapid.api.framework.project.file.ProjectFileUiEvent;
import com.rapid.api.project.event.ProjectFileEvent;
import com.rapid.api.framework.project.primary.ProjectLifecycleEvent;
import com.rapid.framework.data.Key;

/**
 * 项目相关功事件的键名定义
 * @author Scave
 */
public interface ProjectEventKeys {

    /**
     * 文件相关事件
     */
    Key<ProjectFileEvent> FILE = new Key<>(ProjectFileEvent.class);

    /**
     * 文件Ui相关事件
     */
    Key<ProjectFileUiEvent> FILE_UI = new Key<>(ProjectFileUiEvent.class);

    /**
     * 打开工程事件
     */
    Key<ProjectLifecycleEvent> LIFECYCLE = new Key<>(ProjectLifecycleEvent.class);
}
