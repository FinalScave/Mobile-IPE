package com.qiplat.develop.broadcast;

import android.content.Context;
import android.content.Intent;

import com.rapid.api.Platform;
import com.rapid.api.framework.common.CommonEventKeys;
import com.rapid.api.framework.common.intent.IntentKeys;
import com.rapid.android.ui.broadcast.RapidBroadcastReceiver;
import com.qiplat.develop.framework.InternalActionKeys;

/**
 * 系统广播接收器
 *
 * @author Scave
 */
public class SystemReceiver extends RapidBroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (IntentKeys.ACTION_SHUTDOWN.equals(intent.getAction())) {
            Platform.getFramework().performAction0(InternalActionKeys.EXIT_APP);
            return;
        }
        getFramework().dispatchEvent(CommonEventKeys.SYSTEM_RECEIVER, event -> {
            event.onReceive(context, intent);
        });
    }
}
