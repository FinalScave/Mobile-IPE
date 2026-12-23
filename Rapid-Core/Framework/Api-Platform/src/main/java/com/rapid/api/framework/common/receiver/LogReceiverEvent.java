package com.rapid.api.framework.common.receiver;

import com.rapid.framework.event.Event;

/**
 * 日志接收器事件
 */
public interface LogReceiverEvent extends Event {

    /**
     * 接收到日志信息
     * @param logLine 日志行
     */
    void onReceiveLogLine(String logLine);

    /**
     * 接收到崩溃信息
     * @param throwable 崩溃信息
     */
    void onReceiveStackTrace(Throwable throwable);

    /**
     * 接收到运行内存信息
     * @param heapMemory java_heap内存大小
     * @param freeMemory 剩余内存大小
     * @param rssMemory 实际使用物理内存
     */
    void onReceiveAppMemory(long heapMemory, long freeMemory, long rssMemory);

}
