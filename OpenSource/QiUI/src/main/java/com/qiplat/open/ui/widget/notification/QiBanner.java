package com.qiplat.open.ui.widget.notification;

import java.util.List;

public class QiBanner {
    public String notificationId;
    public String content;
    public boolean showProgress;
    public QiNotification.ClickAction[] actions;

    public QiBanner(String notificationId, String content) {
        this(notificationId, content, (QiNotification.ClickAction[]) null);
    }

    public QiBanner(String notificationId, String content, boolean showProgress) {
        this.notificationId = notificationId;
        this.content = content;
        this.showProgress = showProgress;
    }

    public QiBanner(String notificationId, String content, List<QiNotification.ClickAction> actions) {
        this(notificationId, content, actions.toArray(new QiNotification.ClickAction[0]));
    }

    public QiBanner(String notificationId, String content, QiNotification.ClickAction[] actions) {
        this.notificationId = notificationId;
        this.content = content;
        this.actions = actions;
    }
}
