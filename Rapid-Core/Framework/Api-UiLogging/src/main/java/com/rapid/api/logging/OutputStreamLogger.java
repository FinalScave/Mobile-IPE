package com.rapid.api.logging;

import java.io.OutputStream;

/**
 * 输出流日志输出器
 * @author Scave
 */
public class OutputStreamLogger extends OutputStream implements Logger {
    private PrintListener listener;

    @Override
    public void write(final int n) {

    }

    @Override
    public void write(byte[] array, final int n, final int n2) {
        String text = new String(array, n, n2);
        log(new AndroidLogMessage(text));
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
        if (listener != null) {
            listener.onPrintMessage(message);
        }
    }

    @Override
    public void diagnostic(Diagnostic<?> diagnostic) {
        if (listener != null) {
            listener.onPrintDiagnostic(diagnostic);
        }
    }

    @Override
    public void trace(Throwable throwable) {
        if (listener != null) {
            listener.onPrintTrace(throwable);
        }
    }

    @Override
    public void setPrintListener(PrintListener listener) {
        this.listener = listener;
    }

    @Override
    public void clearAll() {
        if (listener != null) {
            listener.onClearAll();
        }
    }
}
