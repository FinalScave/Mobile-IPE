package com.rapid.android.ui.widget.window;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.LinearLayoutCompat;

import com.rapid.api.component.widget.window.Window;
import com.qiplat.open.ui.module.image.QiImageView;
import com.qiplat.open.ui.module.text.QiLinkTextView;
import com.qiplat.open.ui.util.DensityUtils;
import com.rapid.framework.vfs.EmptyVirtualFile;
import com.rapid.framework.vfs.VirtualFile;
import com.rapid.util.collection.CollectionUtils;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

public class ActionGuideWindowView extends LinearLayoutCompat implements Window {
    public final static String CHANNEL_ACTION_GUIDE = "guide";
    public final static URI UNIQUE_URI = URI.create("guide:///开始");
    private String name = "开始";
    private QiLinkTextView linkTextView;
    private QiImageView imageView;
    private VirtualFile virtualFile = new EmptyVirtualFile(name, UNIQUE_URI);
    private final List<OnLinkClickListenerDecorator> listeners = new ArrayList<>(1);

    public ActionGuideWindowView(@NonNull Context context) {
        super(context);
        initView(context);
    }

    private void initView(Context context) {
        setOrientation(VERTICAL);
        setGravity(Gravity.CENTER);
        // 图标
        this.imageView = new QiImageView(context);
        imageView.setScaleType(ImageView.ScaleType.FIT_XY);
        int dp = DensityUtils.dipToPx(context, 120);
        LayoutParams params = new LayoutParams(dp, dp);
        params.topMargin = DensityUtils.dipToPx(context, 80);
        addView(imageView, params);
        // 超链接文本
        this.linkTextView = new QiLinkTextView(context);
        linkTextView.setTextSize(16f);
        linkTextView.setLineSpacing(0, 1.6f);
        linkTextView.setOnLinkClickListener(url -> {
            OnLinkClickListener listener = CollectionUtils.findFirst(listeners, linkClickActionDecorator -> {
                return linkClickActionDecorator.text.equals(url);
            });
            if (listener != null) {
                listener.onLinkClick(url);
            }
        });
        linkTextView.setGravity(Gravity.CENTER | Gravity.LEFT);
        LayoutParams params2 = new LayoutParams(-2, -1, 1f);
        addView(linkTextView, params2);
    }

    public void setIconVisible(boolean visible) {
        if (visible) {
            imageView.setVisibility(View.VISIBLE);
        } else {
            imageView.setVisibility(View.GONE);
        }
    }

    public void setIconResource(int resId) {
        imageView.setImageResource(resId);
    }

    public void setIconDrawable(Drawable drawable) {
        imageView.setImageDrawable(drawable);
    }

    public void appendText(String text) {
        linkTextView.appendText(text);
    }

    public void appendLink(String linkText, OnLinkClickListener action) {
        linkTextView.appendLink(linkText, linkText);
        listeners.add(new OnLinkClickListenerDecorator(linkText, action));
    }

    public void clearText() {
        linkTextView.setText("");
        listeners.clear();
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public View getView() {
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getChannel() {
        return CHANNEL_ACTION_GUIDE;
    }

    @Override
    public VirtualFile getVirtualFile() {
        return virtualFile;
    }

    @Override
    public void openVirtualFile(VirtualFile virtualFile) {
        // do nothing
    }

    @Override
    public void updateVirtualFile(VirtualFile virtualFile) {
        // do nothing
    }

    @Override
    public void onClose() {
        // no nothing
    }

    public interface OnLinkClickListener {
        void onLinkClick(String link);
    }

    private static class OnLinkClickListenerDecorator implements OnLinkClickListener {
        String text;
        OnLinkClickListener listener;

        public OnLinkClickListenerDecorator(String text, OnLinkClickListener listener) {
            this.text = text;
            this.listener = listener;
        }

        @Override
        public void onLinkClick(String link) {
            listener.onLinkClick(link);
        }
    }

}
