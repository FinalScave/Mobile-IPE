package com.rapid.api.logging;

import com.rapid.framework.extension.SafeCommand;

import java.io.IOException;

/**
 * 代理日志输出器，将日志转交给
 * @author Scave
 * @since 4.0#3-alpha22
 */
public class DelegateLogger implements Logger {

    private PrintListener listener;

    public DelegateLogger() {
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
            SafeCommand.exec(listener, l -> l.onPrintMessage(message));
        }
    }

    @Override
    public void diagnostic(Diagnostic<?> diagnostic) {
        if (listener != null) {
            SafeCommand.exec(listener, l -> l.onPrintDiagnostic(diagnostic));
        }
    }

    @Override
    public void trace(Throwable throwable) {
        if (listener != null) {
            SafeCommand.exec(listener, l -> l.onPrintTrace(throwable));
        }
    }


    @Override
    public void setPrintListener(PrintListener listener) {
        this.listener = listener;
    }

    @Override
    public void clearAll() {
        if (listener != null) {
            SafeCommand.exec(listener, PrintListener::onClearAll);
        }
    }

    @Override
    public void close() throws IOException {

    }
}