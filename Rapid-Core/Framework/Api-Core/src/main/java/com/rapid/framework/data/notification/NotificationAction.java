package com.rapid.framework.data.notification;

import com.rapid.framework.action.Action1;
import com.rapid.framework.data.DataHolder;

public interface NotificationAction extends Action1<DataHolder> {
    String getTitle();
}
