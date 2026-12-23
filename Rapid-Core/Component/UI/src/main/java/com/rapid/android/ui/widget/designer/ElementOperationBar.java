package com.rapid.android.ui.widget.designer;

import android.content.Context;
import android.util.AttributeSet;
import android.view.Gravity;
import android.view.View;

import androidx.annotation.StringRes;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.appcompat.widget.LinearLayoutCompat;

import com.rapid.android.ui.R;
import com.rapid.api.component.designer.OperationBar;
import com.rapid.util.android.ContextUtils;

public class ElementOperationBar extends LinearLayoutCompat implements OperationBar {
    private Context context;

    public ElementOperationBar(Context context) {
        this(context, null);
    }

    public ElementOperationBar(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public ElementOperationBar(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initView(context);
    }

    @Override
    public void addButton(String text, OnClickListener listener) {
        // 第一个Button不添加分割线，后面的都要添加分割线
        if (getChildCount() > 0) {
            View view = new View(context);
            view.setBackgroundColor(ContextUtils.getColor(context, R.color.textColorPrimary));
            addView(view, 1, LayoutParams.MATCH_PARENT);
        }
        AppCompatTextView textView = new AppCompatTextView(context);
        textView.setTextColor(ContextUtils.getColor(context, R.color.textColorPrimary));
        ContextUtils.setBackgroundAttr(textView, android.R.attr.selectableItemBackground);
        textView.setTextSize(14f);
        textView.setText(text);
        textView.setGravity(Gravity.CENTER);
        textView.setOnClickListener(listener);
        LayoutParams params = new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.MATCH_PARENT, 1f);
        addView(textView, params);
    }

    public void addButton(@StringRes int resId, OnClickListener listener) {
        addButton(context.getString(resId), listener);
    }

    private void initView(Context context) {
        this.context = context;
        setOrientation(HORIZONTAL);
    }
}
