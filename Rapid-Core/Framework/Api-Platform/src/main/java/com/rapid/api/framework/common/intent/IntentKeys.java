package com.rapid.api.framework.common.intent;

/**
 * Intent信息传输键常量
 * @author Scave
 */
public interface IntentKeys {
    //================================================文件选择器相关定义
    /**
     * 文件选择结果——路径
     */
    String FILE_SELECTION_RESULT = "path";

    /**
     * 文件选择过滤的后缀
     */
    String FILE_SELECTION_FILTER_SUFFIX = "suffixes";

    /**
     * 文件选择模式
     */
    String FILE_SELECTION_MODE = "mode";

    /**
     * 仅选择文件
     */
    int FILE_SELECTION_MODE_FILE_ONLY = 0;
    /**
     * 仅选择文件夹
     */
    int FILE_SELECTION_MODE_DIR_ONLY = 1;
    /**
     * 选择文件和文件夹
     */
    int FILE_SELECTION_MODE_BOTH = 2;

    //==================================================界面传递参数定义
    /**
     * 工程类型
     */
    String PROJECT_TYPE_ID = "project_typeId";

    /**
     * 工程模板索引
     */
    String PROJECT_TEMPLATE_INDEX = "project_template_index";

    /**
     * 程序崩溃日志路径
     */
    String CRASH_LOG_PATH = "crash_path";

    /**
     * 网页URL
     */
    String WEB_URL = "url";

    /**
     * 插件窗口的类名
     */
    String PLUGIN_PAGE_CLASS = "pluginPageClass";

    /**
     * 插件的ID
     */
    String PLUGIN_ID = "pluginId";

    //==================================================Intent Action相关定义
    /**
     * 启动平台
     */
    String ACTION_LAUNCH = "app.intent.action.LAUNCH";
    /**
     * 预览something
     */
    String ACTION_VIEW = "app.intent.action.VIEW";
    /**
     * 关闭平台
     */
    String ACTION_SHUTDOWN = "app.intent.action.SHUTDOWN";
    /**
     * 发送日志信息
     */
    String ACTION_SEND_LOG_LINE = "debug.intent.action.SEND_LOG_LINE";
    /**
     * 发送堆栈信息
     */
    String ACTION_SEND_STACKTRACE = "debug.intent.action.SEND_STACKTRACE";
    /**
     * 发送App内存信息
     */
    String ACTION_SEND_APP_MEMORY = "debug.intent.action.SEND_APP_MEMORY";
    /**
     * 日志信息的Intent key
     */
    String KEY_LOG_LINE = "log_line";
    /**
     * 堆栈信息的Intent key
     */
    String KEY_STACKTRACE = "crash";
    /**
     * 内存信息——vm heap信息的Intent Key
     */
    String KEY_APP_MEMORY_HEAP = "memory_heap";
    /**
     * 内存信息——空闲内存信息的Intent Key
     */
    String KEY_APP_MEMORY_FREE = "memory_free";
    /**
     * 内存信息——累计物理内存信息的Intent Key
     */
    String KEY_APP_MEMORY_RSS = "memory_rss";
}
