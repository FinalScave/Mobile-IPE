package com.qiplat.develop.framework;

import com.rapid.framework.data.notification.Notification;
import com.rapid.framework.data.notification.NotificationLevel;
import com.rapid.framework.data.notification.NotificationManager;

public class SystemNotificationProvider implements NotificationManager.NotificationListener {
    @Override
    public void onFire(NotificationLevel level, Notification notification) {
        // TODO 系统通知实现
    }

    @Override
    public void onClearAll() {

    }
}
