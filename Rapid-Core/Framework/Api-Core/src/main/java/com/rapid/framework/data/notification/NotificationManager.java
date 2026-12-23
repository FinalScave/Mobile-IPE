package com.rapid.framework.data.notification;

import java.util.List;

/**
 * 通知 管理器接口
 */
public interface NotificationManager {
    void fire(NotificationLevel level, Notification notification);

    void doNotShowAgainByGroup(String groupId);

    void doNotShowAgainById(String notificationId);

    List<Notification> getNotifications();

    void clearAll();

    void addNotificationListener(NotificationListener listener);

    void removeNotificationListener(NotificationListener listener);

    interface NotificationListener {
        void onFire(NotificationLevel level, Notification notification);

        void onClearAll();
    }
}
