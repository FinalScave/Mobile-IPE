package com.rapid.framework.data.notification;

import com.rapid.framework.Rapid;
import com.rapid.framework.data.SharedPreferences;
import com.rapid.framework.data.SharedPreferencesImpl;

import org.json.JSONArray;
import org.json.JSONException;

import java.util.ArrayList;
import java.util.List;

public class DefaultNotificationManager implements NotificationManager {
    private final static String KEY_BANNED_GROUPS = "bannedGroups";
    private final static String KEY_BANNED_IDS = "bannedIds";

    private List<Notification> notifications = new ArrayList<>();
    private List<NotificationListener> listeners = new ArrayList<>();
    private SharedPreferences sharedPreferences;
    private List<String> bannedGroupIds;
    private List<String> bannedNotificationIds;

    public DefaultNotificationManager() {
    }

    @Override
    public void fire(NotificationLevel level, Notification notification) {
        checkBannedListsInit();

        if (bannedGroupIds.contains(notification.groupId)
                || bannedNotificationIds.contains(notification.notificationId)) {
            return;
        }
        notifications.add(notification);
        for (NotificationListener listener : listeners) {
            listener.onFire(level, notification);
        }
    }

    @Override
    public void doNotShowAgainByGroup(String groupId) {
        checkBannedListsInit();

        if (bannedGroupIds.contains(groupId)) {
            return;
        }
        ensurePreferenceInit();
        JSONArray bannedGroups = sharedPreferences.getJSONArray(KEY_BANNED_GROUPS);
        if (bannedGroups == null) {
            bannedGroups = new JSONArray();
            sharedPreferences.putJSONArray(KEY_BANNED_GROUPS, bannedGroups);
        }
        bannedGroups.put(groupId);
        sharedPreferences.commit();
        bannedGroupIds.add(groupId);
    }

    @Override
    public void doNotShowAgainById(String notificationId) {
        checkBannedListsInit();

        if (bannedNotificationIds.contains(notificationId)) {
            return;
        }
        ensurePreferenceInit();
        JSONArray bannedIds = sharedPreferences.getJSONArray(KEY_BANNED_IDS);
        if (bannedIds == null) {
            bannedIds = new JSONArray();
            sharedPreferences.putJSONArray(KEY_BANNED_IDS, bannedIds);
        }
        bannedIds.put(notificationId);
        sharedPreferences.commit();
        bannedNotificationIds.add(notificationId);
    }

    @Override
    public List<Notification> getNotifications() {
        return notifications;
    }

    @Override
    public void clearAll() {
        notifications.clear();
    }

    @Override
    public void addNotificationListener(NotificationListener listener) {
        if (!listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    @Override
    public void removeNotificationListener(NotificationListener listener) {
        listeners.remove(listener);
    }

    private void checkBannedListsInit() {
        if (bannedNotificationIds != null && bannedGroupIds != null) {
            return;
        }
        ensurePreferenceInit();
        JSONArray groupArr = sharedPreferences.getJSONArray(KEY_BANNED_GROUPS);
        if (groupArr == null) {
            groupArr = new JSONArray();
        }
        JSONArray idArr = sharedPreferences.getJSONArray(KEY_BANNED_IDS);
        if (idArr == null) {
            idArr = new JSONArray();
        }
        this.bannedGroupIds = new ArrayList<>();
        this.bannedNotificationIds = new ArrayList<>();
        for (int i = 0; i < groupArr.length(); i++) {
            try {
                bannedGroupIds.add(groupArr.getString(i));
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
        for (int i = 0; i < idArr.length(); i++) {
            try {
                bannedNotificationIds.add(idArr.getString(i));
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
    }

    private void ensurePreferenceInit() {
        if (sharedPreferences == null) {
            sharedPreferences = new SharedPreferencesImpl(
                    Rapid.getInstance().getSystemPath().getPrivatePath("notification/config.json"));
        }
    }
}
