package com.rapid.api.framework.common.command;

import com.rapid.util.android.LocaleUtils;
import com.rapid.framework.action.Action;

/**
 * 命令动作
 * @author Scave
 */
public interface Command extends Action {
    String GROUP_ROOT = "";
    String GROUP_PROJECT = "Project";
    String GROUP_EDITOR = "Editor";
    String GROUP_APP = "App";

    /**
     * 获取Command的ID, Id是Command的唯一索引标识
     * @return ID
     */
    String getId();

    /**
     * 获取命令所处的组别
     * @return 组别名称
     */
    String getGroup();

    /**
     * 获取命令名称
     * @return 名称
     */
    String getDisplayName();

    /**
     * 执行命令
     * @return 命令结果
     */
    Object execute(Arguments args);
}
