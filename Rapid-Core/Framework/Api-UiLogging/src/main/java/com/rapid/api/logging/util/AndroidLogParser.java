package com.rapid.api.logging.util;

import com.rapid.api.logging.LogMessage;
import com.rapid.api.logging.AndroidLogMessage;

/**
 * 安卓日志解析器
 * @author Scave
 */
public final class AndroidLogParser {

    /**
     * 根据日志文本解析为LogMessage
     * @param text 日志文本
     * @return 返回LogMessage对象
     */
    public static LogMessage parseLog(String text) {
        LogMessage logMessage;
        try {
            int index = text.indexOf(" ");
            String date = text.substring(0, index);
            text = text.substring(index + 1);
            index = text.indexOf(" ");
            String time = text.substring(0, index);
            text = text.substring(index + 1);
            index = text.indexOf(" ");
            String PID = text.substring(0, index);
            text = text.substring(index + 1);
            index = text.indexOf(" ");
            String TID = text.substring(0, index);
            text = text.substring(index + 1);
            index = text.indexOf(" ");
            String typeName = text.substring(0, index);
            text = text.substring(index + 1);
            String name = null;
            index = text.indexOf(" ");
            if (index != -1) {
                name = text.substring(0, index);
                text = text.substring(index + 1);
            }
            logMessage = new AndroidLogMessage(name, text, date, time, getTypeByName(typeName));
            logMessage.setPID(PID);
            logMessage.setTID(TID);
        } catch (Exception e) {
            logMessage = new AndroidLogMessage(text);
        }
        return logMessage;
    }

    private static int getTypeByName(String name) {
        switch (name) {
            case "E":
                return LogMessage.ERROR;
            case "W":
                return LogMessage.WARNING;
            case "D":
                return LogMessage.DEBUG;
            case "A":
                return LogMessage.ASSERT;
            default:
                return LogMessage.INFO;
        }
    }

}