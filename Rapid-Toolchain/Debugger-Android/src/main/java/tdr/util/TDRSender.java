package tdr.util;

import android.content.Context;
import android.content.Intent;

/**
 * 日志发送器
 * @author Scave
 */
public final class TDRSender {
    private final static String KEY_LOG_LINE = "log_line";
    private final static String KEY_STACKTRACE = "crash";
    private final static String KEY_APP_MEMORY_HEAP = "memory_heap";
    private final static String KEY_APP_MEMORY_FREE = "memory_free";
    private final static String KEY_APP_MEMORY_RSS = "memory_rss";
    private final static String ACTION_SEND_LOG_LINE = "debug.intent.action.SEND_LOG_LINE";
    private final static String ACTION_SEND_STACKTRACE = "debug.intent.action.SEND_STACKTRACE";
    private final static String ACTION_SEND_APP_MEMORY = "debug.intent.action.SEND_APP_MEMORY";

    private static Context context;
    private static String debuggerPkg;

    public static void onContext(Context appContext, String packageName) {
        context = appContext;
        debuggerPkg = packageName;
    }

    public static void sendLogLine(String line) {
        Intent intent = new Intent();
        intent.setPackage(debuggerPkg);
        intent.setAction(ACTION_SEND_LOG_LINE);
        intent.putExtra(KEY_LOG_LINE, line);
        context.sendBroadcast(intent);
    }

    public static void sendStackTrace(Throwable throwable) {
        Intent intent = new Intent();
        intent.setPackage(debuggerPkg);
        intent.setAction(ACTION_SEND_STACKTRACE);
        intent.putExtra(KEY_STACKTRACE, throwable);
        context.sendBroadcast(intent);
    }

    public static void sendAppMemoryInfo(long heap, long free, long rss) {
        Intent intent = new Intent();
        intent.setPackage(debuggerPkg);
        intent.setAction(ACTION_SEND_APP_MEMORY);
        intent.putExtra(KEY_APP_MEMORY_HEAP, heap);
        intent.putExtra(KEY_APP_MEMORY_FREE, free);
        intent.putExtra(KEY_APP_MEMORY_RSS, rss);
        context.sendBroadcast(intent);
    }
}
