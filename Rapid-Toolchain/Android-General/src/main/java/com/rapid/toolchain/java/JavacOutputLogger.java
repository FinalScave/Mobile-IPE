package com.rapid.toolchain.java;

import com.rapid.api.logging.Diagnostic;
import com.rapid.api.logging.LogMessage;
import com.rapid.api.logging.OutputStreamLogger;
import com.rapid.api.logging.PrintListener;
import com.rapid.api.project.toolchain.Tool;

public class JavacOutputLogger extends OutputStreamLogger implements PrintListener {
    private final Tool.OnExecutionCallback callback;

    public JavacOutputLogger(Tool.OnExecutionCallback callback) {
        this.callback = callback;
        setPrintListener(this);
    }

    @Override
    public void onPrintMessage(LogMessage message) {
        if (callback != null) {
            callback.onPrintLine(Tool.LogLevel.INFO, message.getInfo());
        }
    }

    @Override
    public void onPrintDiagnostic(Diagnostic<?> diagnostic) {

    }

    @Override
    public void onPrintTrace(Throwable throwable) {

    }

    @Override
    public void onClearAll() {

    }
}
