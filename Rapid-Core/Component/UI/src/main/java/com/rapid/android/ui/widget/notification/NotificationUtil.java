package com.rapid.android.ui.widget.notification;

import com.qiplat.open.ui.widget.notification.QiBanner;
import com.qiplat.open.ui.widget.notification.QiNotification;
import com.qiplat.open.ui.widget.notification.QiNotificationLevel;
import com.rapid.api.Platform;
import com.rapid.framework.data.notification.Banner;
import com.rapid.framework.data.notification.Notification;
import com.rapid.framework.data.notification.NotificationAction;
import com.rapid.framework.data.notification.NotificationLevel;

final class NotificationUtil {
    public static QiNotificationLevel rapidLevelToQiLevel(NotificationLevel level) {
        switch (level) {
            case WARNING:
                return QiNotificationLevel.WARNING;
            case ERROR:
                return QiNotificationLevel.ERROR;
            default:
                return QiNotificationLevel.INFO;
        }
    }

    public static QiNotification rapidNotyToQiNoty(Notification notification) {
        QiNotification.ClickAction[] clickActions = null;
        if (notification.actions != null) {
            clickActions = new QiNotification.ClickAction[notification.actions.length];
            for (int i = 0; i < notification.actions.length; i++) {
                NotificationAction action = notification.actions[i];
                clickActions[i] = new QiNotification.ClickAction(action.getTitle(), v -> {
                    action.perform(Platform.getFramework().getDataHolder());
                });
            }
        }
        return new QiNotification(
                notification.groupId,
                notification.notificationId,
                notification.title,
                notification.content,
                clickActions
        );
    }

    public static QiBanner rapidBannerToQiBanner(Banner banner) {
        QiNotification.ClickAction[] clickActions = null;
        if (banner.actions != null) {
            clickActions = new QiNotification.ClickAction[banner.actions.length];
            for (int i = 0; i < banner.actions.length; i++) {
                NotificationAction action = banner.actions[i];
                clickActions[i] = new QiNotification.ClickAction(action.getTitle(), v -> {
                    action.perform(Platform.getFramework().getDataHolder());
                });
            }
        }
        return new QiBanner(
                banner.notificationId,
                banner.content,
                clickActions
        );
    }
}
