package com.qiplat.develop.framework;

import android.content.Context;

import com.rapid.api.ext.framework.BaseObject;

public abstract class ExtObject extends BaseObject {
    public String getString(int resId) {
        return getApplicationContext().getString(resId);
    }

    public String getString(int resId, Object... args) {
        return getApplicationContext().getString(resId, args);
    }

    public String getString(Context context, int resId) {
        return context.getString(resId);
    }

    public String getString(Context context, int resId, Object... args) {
        return context.getString(resId, args);
    }
}
