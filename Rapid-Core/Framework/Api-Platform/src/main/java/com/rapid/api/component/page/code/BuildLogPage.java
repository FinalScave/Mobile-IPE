package com.rapid.api.component.page.code;

import com.rapid.api.component.page.side.ToolPage;
import com.rapid.api.component.widget.log.LogView;
import com.rapid.api.logging.Logger;

/**
 * 构建日志工具页面
 * @author Scave
 */
public interface BuildLogPage extends ToolPage {
    String ID_BUILD_LOG = "build-log";

    /**
     * 获取日志视图
     *
     * @return LogCatView
     */
    LogView getLogView();

    /**
     * 设置日志输出器
     * @param logger 日志输出器
     */
    void setLogger(Logger logger);
}
