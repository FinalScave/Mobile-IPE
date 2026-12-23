package com.qiplat.open.ui.widget.notification;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.core.content.ContextCompat;
import androidx.core.widget.ImageViewCompat;

import com.qiplat.open.ui.R;
import com.qiplat.open.ui.util.DensityUtils;

public class QiBalloonView extends FrameLayout {
    private final Context context;
    private ImageView iconView;
    private TextView titleView;
    private ImageView closeView;
    private TextView contentView;
    private LinearLayout actionRoot;
    private int errorColor = 0XCEE64646;
    private int warningColor = 0XCEFFC107;
    private int infoColor = 0XBB52C957;
    private OnCloseListener onCloseListener;

    public QiBalloonView(@NonNull Context context) {
        this(context, null);
    }

    public QiBalloonView(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public QiBalloonView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        this.context = context;
        initView(context);
    }

    public void setOnCloseListener(OnCloseListener onCloseListener) {
        this.onCloseListener = onCloseListener;
    }

    public void fire(QiNotificationLevel level, QiNotification notification) {
        switch (level) {
            case INFO: {
                iconView.setImageResource(R.drawable.ic_message_info);
                ImageViewCompat.setImageTintList(iconView, ColorStateList.valueOf(infoColor));
                break;
            }
            case WARNING: {
                iconView.setImageResource(R.drawable.ic_message_warning);
                ImageViewCompat.setImageTintList(iconView, ColorStateList.valueOf(warningColor));
                break;
            }
            case ERROR: {
                iconView.setImageResource(R.drawable.ic_message_error);
                ImageViewCompat.setImageTintList(iconView, ColorStateList.valueOf(errorColor));
                break;
            }
        }
        titleView.setText(notification.title);
        contentView.setText(notification.content);
        actionRoot.removeAllViews();
        if (notification.clickActions == null) {
            actionRoot.setVisibility(GONE);
        } else {
            actionRoot.setVisibility(VISIBLE);
            for (QiNotification.ClickAction action : notification.clickActions) {
                TextView actionButton = createActionButton(action);
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-2, -2);
                params.leftMargin = DensityUtils.dipToPx(context, 15);
                actionRoot.addView(actionButton, params);
            }
        }
    }

    private void initView(Context context) {
        View.inflate(context, R.layout.widget_balloon_view, this);
        this.iconView = findViewById(R.id.notification_icon);
        this.titleView = findViewById(R.id.notification_title);
        this.closeView = findViewById(R.id.notification_close);
        this.contentView = findViewById(R.id.notification_content);
        this.actionRoot = findViewById(R.id.notification_actions_root);

        closeView.setOnClickListener(v -> {
            if (onCloseListener != null) {
                onCloseListener.onClose(this);
            }
        });

        // 防止事件穿透
        this.setOnClickListener(v -> {
            // do nothing
        });
    }

    private TextView createActionButton(QiNotification.ClickAction action) {
        TextView actionButton = new AppCompatTextView(context);
        actionButton.setText(action.title);
        actionButton.setTextSize(14f);
        actionButton.setBackground(null);
        actionButton.setTextColor(ContextCompat.getColor(context, R.color.colorPrimary));
        actionButton.setGravity(Gravity.CENTER | Gravity.RIGHT);
        actionButton.getPaint().setFlags(Paint.UNDERLINE_TEXT_FLAG);
        actionButton.setOnClickListener(v -> {
            if (action.listener != null) {
                action.listener.onClick(v);
            } else {
                ViewGroup parent = (ViewGroup) getParent();
                parent.removeView(this);
            }
        });
        return actionButton;
    }

    public interface OnCloseListener {
        void onClose(QiBalloonView view);
    }
}
