package com.rapid.api.component.page.code;

import com.rapid.api.component.page.side.ToolPage;
import com.rapid.api.component.widget.log.LogView;

/**
 * 调试日志工具页面
 * @author Scave
 */
public interface DebugLogPage extends ToolPage {
    String ID_DEBUG_LOG = "debug-log";

    /**
     * 获取日志视图
     *
     * @return LogCatView
     */
    LogView getLogView();
}
