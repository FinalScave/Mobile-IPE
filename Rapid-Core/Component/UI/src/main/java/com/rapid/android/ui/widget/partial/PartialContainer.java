package com.rapid.android.ui.widget.partial;

import android.content.Context;
import android.content.Intent;
import android.util.AttributeSet;
import android.view.View;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.rapid.api.component.widget.partial.PartialPage;

public class PartialContainer extends FrameLayout implements com.rapid.api.component.widget.partial.PartialContainer {
    private PartialPage page;

    public PartialContainer(@NonNull Context context) {
        super(context);
    }

    public PartialContainer(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    public PartialContainer(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public PartialContainer(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
    }

    @Override
    public void setPartialPage(PartialPage page) {
        this.page = page;
        page.attachContext(getContext());
        View view = page.onCreateView(getContext(), this);
        //addView(view);
    }

    @Override
    public void onPause() {
        if (page != null) {
            page.onPause();
        }
    }

    @Override
    public void onStop() {
        if (page != null) {
            page.onStop();
        }
    }

    @Override
    public void onResume() {
        if (page != null) {
            page.onResume();
        }
    }

    @Override
    public void onDestroy() {
        if (page != null) {
            page.onDestroy();
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        if (page != null) {
            page.onActivityResult(requestCode, resultCode, data);
        }
    }
}
