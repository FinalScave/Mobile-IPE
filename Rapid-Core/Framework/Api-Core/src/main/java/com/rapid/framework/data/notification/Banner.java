package com.rapid.framework.data.notification;

import java.util.List;

public class Banner {
    public String notificationId;
    public String content;
    public boolean showProgress;
    public NotificationAction[] actions;

    public Banner(String notificationId, String content) {
        this(notificationId, content, (NotificationAction[]) null);
    }

    public Banner(String notificationId, String content, boolean showProgress) {
        this.notificationId = notificationId;
        this.content = content;
        this.showProgress = showProgress;
    }

    public Banner(String notificationId, String content, List<NotificationAction> actions) {
        this(notificationId, content, actions.toArray(new NotificationAction[0]));
    }

    public Banner(String notificationId, String content, NotificationAction[] actions) {
        this.notificationId = notificationId;
        this.content = content;
        this.actions = actions;
    }
}
