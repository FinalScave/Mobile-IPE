package com.rapid.api.logging;

import java.io.Closeable;

/**
 * 日志接口
 *
 * @author Scave
 */
public interface Logger extends Closeable {
    /**
     * 输出日志信息
     *
     * @param text 日志信息
     */
    void info(String text);

    /**
     * 输出警告信息
     *
     * @param text 日志信息
     */
    void warning(String text);

    /**
     * 输出错误信息
     *
     * @param text 日志信息
     */
    void error(String text);

    /**
     * 输出日志信息
     *
     * @param message 包装的日志信息
     */
    void log(LogMessage message);

    /**
     * 输出诊断信息
     *
     * @param diagnostic 包装的日志诊断信息
     */
    void diagnostic(Diagnostic<?> diagnostic);

    /**
     * 输出堆栈信息
     *
     * @param throwable 可抛出移除类对象
     */
    void trace(Throwable throwable);

    /**
     * 设置打印监听器
     *
     * @param listener 打印监听器
     */
    void setPrintListener(PrintListener listener);

    /**
     * 清除所有日志
     */
    void clearAll();
}