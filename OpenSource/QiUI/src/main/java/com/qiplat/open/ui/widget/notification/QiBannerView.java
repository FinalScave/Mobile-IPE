package com.qiplat.open.ui.widget.notification;

import android.content.Context;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.appcompat.widget.LinearLayoutCompat;

import com.qiplat.open.ui.R;
import com.qiplat.open.ui.util.DensityUtils;
import com.qiplat.open.ui.util.ViewUtils;

/**
 * 书契Banner视图
 * @author Scave
 */
public class QiBannerView extends FrameLayout {
    private final Context context;
    private AppCompatImageView iconView;
    private AppCompatTextView contentView;
    private ProgressBar progressBar;
    private LinearLayoutCompat bannerTopRoot;
    private LinearLayoutCompat actionViewRoot;

    public QiBannerView(@NonNull Context context) {
        this(context, null);
    }

    public QiBannerView(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public QiBannerView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        this.context = context;
        initView();
    }

    /**
     * 显示消息
     * @param banner 显示消息的参数
     */
    public void show(QiNotificationLevel level, QiBanner banner) {
        if (getVisibility() == GONE) {
            setVisibility(VISIBLE);
        }
        switch (level) {
            case ERROR:
                iconView.setImageResource(R.drawable.ic_message_error);
                break;
            case WARNING:
                iconView.setImageResource(R.drawable.ic_message_warning);
                break;
            case INFO:
                iconView.setImageResource(R.drawable.ic_message_info);
                break;
        }
        contentView.setText(banner.content);
        bannerTopRoot.setBackgroundColor(getColor(level));
        if (banner.showProgress) {
            progressBar.setVisibility(View.VISIBLE);
        } else {
            progressBar.setVisibility(View.GONE);
        }
        // Actions
        actionViewRoot.removeAllViews();
        if (banner.actions != null) {
            QiNotification.ClickAction[] actions = banner.actions;
            for (int i = 0, len = actions.length; i < len; i++) {
                QiNotification.ClickAction action = actions[i];
                TextView actionButton = createActionButton(action);
                if (i > 0) {
                    LinearLayoutCompat.LayoutParams params =
                            new LinearLayoutCompat.LayoutParams(-2, -2);
                    params.leftMargin = DensityUtils.dipToPx(context, 10);
                    actionViewRoot.addView(actionButton, params);
                } else {
                    actionViewRoot.addView(actionButton);
                }
            }
        }
    }

    public void dismiss() {
        setVisibility(GONE);
    }

    private void initView() {
        View.inflate(context, R.layout.widget_banner_view, this);
        this.iconView = findViewById(R.id.banner_icon);
        this.contentView = findViewById(R.id.banner_content);
        this.progressBar = findViewById(R.id.banner_progress);
        this.bannerTopRoot = findViewById(R.id.banner_top_root);
        this.actionViewRoot = findViewById(R.id.banner_actions_root);
    }

    private TextView createActionButton(QiNotification.ClickAction action) {
        int textColor = ViewUtils.getAttributeColor(context, R.attr.BannerTextColor);
        TextView actionButton = new AppCompatTextView(context);
        actionButton.setText(action.title);
        actionButton.setTextSize(13f);
        actionButton.setBackground(null);
        actionButton.setTextColor(textColor);
        actionButton.setGravity(Gravity.CENTER);
        actionButton.getPaint().setFlags(Paint.UNDERLINE_TEXT_FLAG);
        actionButton.setOnClickListener(v -> {
            dismiss();
            if (action.listener != null) {
                action.listener.onClick(v);
            }
        });
        return actionButton;
    }

    private int getColor(QiNotificationLevel level) {
        int color = 0;
        switch (level) {
            case ERROR:
                color = ViewUtils.getAttributeColor(context, R.attr.BannerErrorColor);
                break;
            case WARNING:
                color = ViewUtils.getAttributeColor(context, R.attr.BannerWarningColor);
                break;
            case INFO:
                color = ViewUtils.getAttributeColor(context, R.attr.BannerInfoColor);
                break;
        }
        return color;
    }
}
