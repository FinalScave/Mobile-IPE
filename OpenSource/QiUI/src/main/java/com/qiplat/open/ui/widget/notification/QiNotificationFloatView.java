package com.qiplat.open.ui.widget.notification;

import android.content.Context;
import android.util.AttributeSet;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.qiplat.open.ui.util.DensityUtils;

public class QiNotificationFloatView extends LinearLayout {
    private Context context;
    private int maxNotificationCount = 3;
    private long autoDismissTime = 0;

    public QiNotificationFloatView(@NonNull Context context) {
        this(context, null);
    }

    public QiNotificationFloatView(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public QiNotificationFloatView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        this.context = context;
        initView();
    }

    public void setMaxNotificationCount(int maxNotificationCount) {
        this.maxNotificationCount = maxNotificationCount;
    }

    public void setAutoDismissTime(long autoDismissTime) {
        this.autoDismissTime = autoDismissTime;
    }

    public void fire(QiNotificationLevel level, QiNotification notification) {
        QiBalloonView balloonView = new QiBalloonView(context);
        balloonView.fire(level, notification);
        int childCount = getChildCount();
        LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        params.rightMargin = DensityUtils.dipToPx(context, 10);
        if (childCount > 0) {
            if (childCount >= maxNotificationCount) {
                removeViewAt(0);
            }
            params.topMargin = DensityUtils.dipToPx(context, 15);
        }
        addView(balloonView, params);
        balloonView.setOnCloseListener(this::removeView);
        if (autoDismissTime > 0) {
            postDelayed(() -> {
              removeView(balloonView);
            }, autoDismissTime);
        }
    }

    public void clearAll() {
        removeAllViews();
    }

    private void initView() {
        setOrientation(VERTICAL);
    }
}
