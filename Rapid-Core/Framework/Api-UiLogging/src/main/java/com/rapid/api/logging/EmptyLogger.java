package com.rapid.api.logging;

import java.io.IOException;

/**
 * 空日志打印器，不实现任何功能
 * @author Scave
 */
public class EmptyLogger implements Logger {

    @Override
    public void info(String text) {

    }

    @Override
    public void warning(String text) {

    }

    @Override
    public void error(String text) {

    }

    @Override
    public void log(LogMessage message) {

    }

    @Override
    public void diagnostic(Diagnostic<?> diagnostic) {

    }

    @Override
    public void trace(Throwable throwable) {

    }

    @Override
    public void setPrintListener(PrintListener listener) {

    }

    @Override
    public void clearAll() {

    }

    @Override
    public void close() throws IOException {

    }
}
