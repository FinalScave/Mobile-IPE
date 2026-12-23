package com.rapid.util;

/**
 * 堆栈信息工具
 * @author Scave
 */
public final class TraceUtils {

    /**
     * 获取堆栈信息
     * @param throwable 可抛出移除信息
     * @return 返回堆栈信息文本
     */
    public static String getString(Throwable throwable) {
        StringBuilder builder = new StringBuilder();
        Throwable cause = throwable.getCause();
        if (cause != null) {
            builder.append(getString(cause));
        }
        builder.append(System.lineSeparator());
        builder.append(throwable.getMessage());
        builder.append(System.lineSeparator());
        for (StackTraceElement stackTraceElement : throwable.getStackTrace()) {
            builder.append(stackTraceElement.toString());
            builder.append(System.lineSeparator());
        }
        return builder.toString();
    }
}
