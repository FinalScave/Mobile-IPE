package com.rapid.api.framework;

import com.rapid.api.framework.project.file.ProjectFileUiEvent;
import com.rapid.internal.extension.ExtensionPoints;
import com.rapid.api.framework.common.CommonEventKeys;
import com.rapid.api.framework.common.receiver.LogReceiverEvent;
import com.rapid.api.framework.common.receiver.SystemReceiverEvent;
import com.rapid.api.framework.domain.window.WindowEvent;
import com.rapid.api.project.event.ProjectFileEvent;
import com.rapid.api.framework.project.primary.ProjectLifecycleEvent;
import com.rapid.framework.data.Key;
import com.rapid.framework.data.NonCopyable;
import com.rapid.framework.extension.annotation.ExtendBy;

/**
 * 事件的键名定义
 */
public interface EventKeys extends NonCopyable {
    /**
     * 日志接收器被创建
     */
    @ExtendBy(ExtensionPoints.LOG_RECEIVER_EVENT)
    Key<LogReceiverEvent> LOG_RECEIVER = CommonEventKeys.LOG_RECEIVER;

    /**
     * 系统广播接收器被创建
     */
    @ExtendBy(ExtensionPoints.SYSTEM_RECEIVER_EVENT)
    Key<SystemReceiverEvent> SYSTEM_RECEIVER = CommonEventKeys.SYSTEM_RECEIVER;

    /**
     * 文件相关事件
     */
    @ExtendBy(ExtensionPoints.PROJECT_FILE_EVENT)
    Key<ProjectFileEvent> FILE = new Key<>(ProjectFileEvent.class);

    /**
     * 文件Ui相关事件
     */
    @ExtendBy(ExtensionPoints.PROJECT_FILE_UI_EVENT)
    Key<ProjectFileUiEvent> FILE_UI = new Key<>(ProjectFileUiEvent.class);

    /**
     * 打开工程事件
     */
    @ExtendBy(ExtensionPoints.PROJECT_LIFECYCLE_EVENT)
    Key<ProjectLifecycleEvent> LIFECYCLE = new Key<>(ProjectLifecycleEvent.class);

    /**
     * 编辑窗口事件
     */
    @ExtendBy(ExtensionPoints.WINDOW_EVENT)
    Key<WindowEvent> WINDOW = new Key<>(WindowEvent.class);
}
