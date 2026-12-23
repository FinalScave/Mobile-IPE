package com.rapid.api.logging;

/**
 * 日志打印监听器
 * @author Scave
 */
public interface PrintListener {

    /**
     * 打印日志信息
     *
     * @param message 日志信息对象
     */
    void onPrintMessage(LogMessage message);

    /**
     * 打印诊断信息
     *
     * @param diagnostic 诊断信息对象
     */
    void onPrintDiagnostic(Diagnostic<?> diagnostic);

    /**
     * 打印异常堆栈信息
     *
     * @param throwable 可抛出移除类对象
     */
    void onPrintTrace(Throwable throwable);

    /**
     * 被清除所有日志
     */
    void onClearAll();
}
