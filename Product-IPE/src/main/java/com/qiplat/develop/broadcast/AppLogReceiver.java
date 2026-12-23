package com.qiplat.develop.broadcast;

import android.content.Context;
import android.content.Intent;

import com.rapid.android.ui.broadcast.RapidBroadcastReceiver;
import com.rapid.api.framework.common.CommonEventKeys;
import com.rapid.api.framework.common.intent.IntentKeys;
import com.rapid.api.component.broadcast.LogReceiver;

/**
 * 日志接收器
 *
 * @author Scave
 */
public class AppLogReceiver extends RapidBroadcastReceiver implements LogReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        switch (intent.getAction()) {
            case IntentKeys.ACTION_SEND_LOG_LINE:
                String logLine = intent.getStringExtra(IntentKeys.KEY_LOG_LINE);
                onReceiveLogLine(logLine);
                break;
            case IntentKeys.ACTION_SEND_STACKTRACE:
                Throwable throwable = (Throwable) intent.getSerializableExtra(IntentKeys.KEY_STACKTRACE);
                onReceiveStackTrace(throwable);
                break;
            case IntentKeys.ACTION_SEND_APP_MEMORY:
                if (intent.hasExtra(IntentKeys.KEY_APP_MEMORY_HEAP)
                        && intent.hasExtra(IntentKeys.KEY_APP_MEMORY_FREE)
                        && intent.hasExtra(IntentKeys.KEY_APP_MEMORY_RSS)) {
                    onReceiveAppMemory(
                            intent.getLongExtra(IntentKeys.KEY_APP_MEMORY_HEAP, 0),
                            intent.getLongExtra(IntentKeys.KEY_APP_MEMORY_FREE, 0),
                            intent.getLongExtra(IntentKeys.KEY_APP_MEMORY_RSS, 0)
                    );
                }
                break;
        }
    }

    @Override
    public void onReceiveLogLine(String logLine) {
        getFramework().dispatchEvent(CommonEventKeys.LOG_RECEIVER, event -> event.onReceiveLogLine(logLine));
    }

    @Override
    public void onReceiveStackTrace(Throwable throwable) {
        getFramework().dispatchEvent(CommonEventKeys.LOG_RECEIVER, event -> event.onReceiveStackTrace(throwable));
    }

    @Override
    public void onReceiveAppMemory(long heapMemory, long freeMemory, long rssMemory) {
        getFramework().dispatchEvent(CommonEventKeys.LOG_RECEIVER,
                event -> event.onReceiveAppMemory(heapMemory, freeMemory, rssMemory));
    }
}
