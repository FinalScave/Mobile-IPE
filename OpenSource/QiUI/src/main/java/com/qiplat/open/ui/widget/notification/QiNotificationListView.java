package com.qiplat.open.ui.widget.notification;

import android.content.Context;
import android.util.AttributeSet;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public class QiNotificationListView extends LinearLayout {
    public QiNotificationListView(@NonNull Context context) {
        this(context, null);
    }

    public QiNotificationListView(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public QiNotificationListView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }
}
