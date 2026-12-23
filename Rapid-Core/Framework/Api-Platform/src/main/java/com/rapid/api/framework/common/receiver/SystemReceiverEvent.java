package com.rapid.api.framework.common.receiver;

import android.content.Context;
import android.content.Intent;

import com.rapid.framework.event.Event;

/**
 * 系统广播接收器事件
 */
public interface SystemReceiverEvent extends Event {

    void onReceive(Context context, Intent intent);
}
