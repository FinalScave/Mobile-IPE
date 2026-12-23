package com.rapid.api.ext.plugin;

import android.app.Activity;
import android.content.Context;

import com.rapid.api.Platform;
import com.rapid.api.ext.framework.BaseObject;

public abstract class PluginObject extends BaseObject {
    public Context availableContext() {
        if (this.getClass().getClassLoader() == Platform.class.getClassLoader()) {
            Activity activity = Platform.getActivity();
            if (activity != null) {
                return activity;
            }
            return Platform.getApplicationContext();
        }
        return AndroidPlugins.getContext(this);
    }

    public String getString(int resId) {
        return availableContext().getString(resId);
    }

    public String getString(int resId, Object... args) {
        return availableContext().getString(resId, args);
    }

    public String getString(Context context, int resId) {
        return context.getString(resId);
    }

    public String getString(Context context, int resId, Object... args) {
        return context.getString(resId, args);
    }
}
