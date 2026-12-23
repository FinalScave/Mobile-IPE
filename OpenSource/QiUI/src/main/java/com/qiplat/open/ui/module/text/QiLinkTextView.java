package com.qiplat.open.ui.module.text;

import android.content.Context;
import android.graphics.Typeface;
import android.text.Spannable;
import android.text.SpannableStringBuilder;
import android.text.TextPaint;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.ColorInt;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatTextView;

/**
 * 超链接文本视图
 * @author Scave
 */
public class QiLinkTextView extends AppCompatTextView {
    private OnLinkClickListener listener;
    @ColorInt
    private int linkColor = 0xff2196f3;

    public QiLinkTextView(@NonNull Context context) {
        super(context);
        initView();
    }

    public QiLinkTextView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        initView();
    }

    public QiLinkTextView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initView();
    }

    private void initView() {
        setText("");
        setMaxEms(48);
        setTextIsSelectable(true);
        setTypeface(Typeface.MONOSPACE);
        setMovementMethod(LinkMovementMethod.getInstance());
    }

    public void appendText(String text) {
        append(text);
    }

    /**
     * 添加超链接文本
     * @param name 显示的名称
     * @param url 链接
     */
    public void appendLink(String name, String url) {
        SpannableStringBuilder spanBuilder = new SpannableStringBuilder(name);
        ClickableLinkSpan linkSpan = new ClickableLinkSpan(url);
        spanBuilder.setSpan(linkSpan, 0, name.length(), Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
        append(spanBuilder);
    }

    public void setLinkColor(@ColorInt int color) {
        this.linkColor = color;
    }

    class ClickableLinkSpan extends ClickableSpan {
        private final String url;

        ClickableLinkSpan(String url) {
            this.url = url;
        }

        @Override
        public void onClick(View widget) {
            if (listener != null) {
                listener.onLinkClick(url);
            }
        }

        @Override
        public void updateDrawState(@NonNull TextPaint ds) {
            super.updateDrawState(ds);
            ds.setColor(linkColor);
        }
    }

    public void setOnLinkClickListener(OnLinkClickListener listener) {
        this.listener = listener;
    }

    /**
     * 链接点击监听器
     */
    public interface OnLinkClickListener {
        void onLinkClick(String url);
    }
}
