package com.rapid.api.graphics.icon;

import android.app.Activity;
import android.content.Context;
import android.graphics.drawable.Drawable;

import androidx.core.content.ContextCompat;

import com.rapid.api.Platform;
import com.rapid.api.framework.common.CommonDataKeys;

public class ResIcon implements Icon {
    private final Drawable drawable;

    public ResIcon(Context context, int resId) {
        this.drawable = ContextCompat.getDrawable(context, resId);
    }

    public ResIcon(int resId) {
        Activity activity = Platform.getData(CommonDataKeys.ACTIVITY);
        this.drawable = ContextCompat.getDrawable(activity, resId);
    }

    @Override
    public Drawable getDrawable() {
        return drawable;
    }

    @Override
    public Drawable newDrawable() {
        return drawable.getConstantState().newDrawable();
    }
}
