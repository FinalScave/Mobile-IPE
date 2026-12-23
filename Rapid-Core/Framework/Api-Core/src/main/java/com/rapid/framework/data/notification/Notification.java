package com.rapid.framework.data.notification;

import java.util.List;

public class Notification {
    public final static String GROUP_SYSTEM = "System";
    public final static String GROUP_BUILD = "Build";

    public String groupId;
    public String notificationId;
    public String title;
    public String content;
    public NotificationAction[] actions;

    public Notification(String groupId, String notificationId, String title, String content) {
        this(groupId, notificationId, title, content, (NotificationAction[]) null);
    }

    public Notification(String groupId, String notificationId, String title, String content, List<NotificationAction> actions) {
        this(groupId, notificationId, title, content, actions.toArray(new NotificationAction[0]));
    }

    public Notification(String groupId, String notificationId, String title, String content, NotificationAction[] actions) {
        this.groupId = groupId;
        this.notificationId = notificationId;
        this.title = title;
        this.content = content;
        this.actions = actions;
    }
}
