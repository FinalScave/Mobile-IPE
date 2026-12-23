package com.qiplat.open.ui.widget.notification;

import android.view.View;

import java.util.List;

public class QiNotification {
    public String groupId;
    public String notificationId;
    public String title;
    public String content;
    public ClickAction[] clickActions;

    public QiNotification(String groupId, String notificationId, String title, String content) {
        this(groupId, notificationId, title, content, (ClickAction[]) null);
    }

    public QiNotification(String groupId, String notificationId,
                          String title, String content, List<ClickAction> clickActions) {
        this(groupId, notificationId, title, content, clickActions.toArray(new ClickAction[0]));
    }

    public QiNotification(String groupId, String notificationId,
                          String title, String content, ClickAction[] clickActions) {
        this.groupId = groupId;
        this.notificationId = notificationId;
        this.title = title;
        this.content = content;
        this.clickActions = clickActions;
    }

    public static class ClickAction {
        public final String title;
        public final View.OnClickListener listener;

        public ClickAction(String title, View.OnClickListener listener) {
            this.title = title;
            this.listener = listener;
        }
    }
}
