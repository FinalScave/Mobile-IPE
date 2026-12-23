package com.rapid.api.logging;

import android.util.Log;

import java.io.IOException;

/**
 * 系统默认日志输出
 * @author Scave
 */
public class SystemLogger implements Logger {

    private final static String TAG = "Tiecode";

    @Override
    public void info(String text) {
        Log.i(TAG, text);
    }

    @Override
    public void warning(String text) {
        Log.w(TAG, text);
    }

    @Override
    public void error(String text) {
        Log.e(TAG, text);
    }

    @Override
    public void log(LogMessage message) {
        switch (message.getKind()) {
            case LogMessage.INFO:
                Log.i(TAG, message.toString());
                break;
            case LogMessage.DEBUG:
                Log.d(TAG, message.toString());
                break;
            case LogMessage.ASSERT:
                Log.v(TAG, message.toString());
                break;
            case LogMessage.WARNING:
                Log.w(TAG, message.toString());
                break;
            case LogMessage.ERROR:
                Log.e(TAG, message.toString());
                break;
        }
    }

    @Override
    public void diagnostic(Diagnostic<?> diagnostic) {
        switch (diagnostic.getKind()) {
            case Diagnostic.KIND_NOTE:
                Log.i(TAG, diagnostic.toString());
                break;
            case Diagnostic.KIND_WARNING:
                Log.w(TAG, diagnostic.toString());
                break;
            case Diagnostic.KIND_MANDATORY_WARNING:
            case Diagnostic.KIND_ERROR:
                Log.e(TAG, diagnostic.toString());
                break;
            case Diagnostic.KIND_OTHER:
                Log.d(TAG, diagnostic.toString());
                break;
        }
    }

    @Override
    public void trace(Throwable throwable) {
        System.out.println(throwable);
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
