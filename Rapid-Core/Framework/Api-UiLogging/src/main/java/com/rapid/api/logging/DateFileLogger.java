package com.rapid.api.logging;

import android.annotation.SuppressLint;

import com.rapid.util.TraceUtils;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.text.SimpleDateFormat;

/**
 * 按日期的文件日志器，用于将日志输出到对应日期文件中
 *
 * @author Scave
 */
public class DateFileLogger implements Logger {
    @SuppressLint("SimpleDateFormat")
    private final static SimpleDateFormat LOG_FORMAT = new SimpleDateFormat("[HH:mm:ss.SSS]");

    private final OutputStreamWriter writer;
    private final FileOutputStream stream;

    public DateFileLogger(String logDirPath) throws IOException {
        this(new File(logDirPath));
    }

    @SuppressLint("SimpleDateFormat")
    public DateFileLogger(File logDir) throws IOException {
        @SuppressLint("SimpleDateFormat")
        final SimpleDateFormat fileFormat = new SimpleDateFormat("yyyy-MM-dd");
        long time = System.currentTimeMillis();
        String name = fileFormat.format(time) + ".log";
        if (!logDir.exists()) {
            logDir.mkdir();
        }
        File file = new File(logDir, name);
        if (!file.exists()) {
            file.createNewFile();
        }
        stream = new FileOutputStream(file, true);
        writer = new OutputStreamWriter(stream);
    }

    private String time() {
        long time = System.currentTimeMillis();
        return LOG_FORMAT.format(time);
    }

    private String getPrefix(LogMessage message) {
        String result = time() + "@";
        switch (message.getKind()) {
            case LogMessage.WARNING:
                result += "W";
                break;
            case LogMessage.ERROR:
                result += "E";
                break;
            case LogMessage.DEBUG:
                result += "D";
                break;
            default:
                result += "I";
                break;
        }
        return result;
    }

    private String getPrefix(Diagnostic diagnostic) {
        String result = time() + "@";
        switch (diagnostic.getKind()) {
            case Diagnostic.KIND_WARNING:
            case Diagnostic.KIND_MANDATORY_WARNING:
                result += "W";
                break;
            case Diagnostic.KIND_ERROR:
                result += "E";
                break;
            default:
                result += "I";
                break;
        }
        return result;
    }

    @Override
    public void info(String text) {
        log(new AndroidLogMessage(text));
    }

    @Override
    public void warning(String text) {
        log(new AndroidLogMessage(text, LogMessage.WARNING));
    }

    @Override
    public void error(String text) {
        log(new AndroidLogMessage(text, LogMessage.ERROR));
    }

    @Override
    public void log(LogMessage message) {
        String tmp = getPrefix(message) + " " + message.toString();
        System.out.println(tmp);
        try {
            writer.append(tmp).append("\r\n");
            writer.flush();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void diagnostic(Diagnostic<?> diagnostic) {
        String tmp = getPrefix(diagnostic) + " " + diagnostic.toString();
        System.out.println(tmp);
        try {
            writer.append(tmp).append("\r\n");
            writer.flush();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void trace(Throwable throwable) {
        String tmp = time() + "@E " +  TraceUtils.getString(throwable);
        System.err.println(tmp);
        try {
            writer.append(tmp).append("\r\n");
            writer.flush();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void setPrintListener(PrintListener listener) {

    }

    @Override
    public void clearAll() {

    }

    @Override
    public void close() throws IOException {
        stream.close();
        writer.close();
    }
}