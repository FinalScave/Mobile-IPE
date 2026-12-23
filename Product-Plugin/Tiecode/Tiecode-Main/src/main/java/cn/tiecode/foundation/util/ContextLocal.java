package cn.tiecode.foundation.util;

import android.app.Activity;
import android.content.Context;
import android.graphics.drawable.Drawable;

import androidx.annotation.DrawableRes;
import androidx.core.content.ContextCompat;

import com.rapid.api.Platform;
import com.rapid.api.ext.plugin.AndroidPlugins;
import com.rapid.util.android.AssetUtils;

import java.io.IOException;

public final class ContextLocal {

    /**
     * 获取当前环境下应当使用的Context，
     * 该方法会自动判定插件是在内部加载还是在外部加载的，
     * 从而根据情况获取书契的Context或插件的外部Context
     */
    public static Context currentContext() {
        if (ContextLocal.class.getClassLoader() != Platform.class.getClassLoader()) {
            return AndroidPlugins.getContext(ContextLocal.class);
        }
        Activity activity = Platform.getActivity();
        if (activity == null) {
            return Platform.getApplicationContext();
        }
        return activity;
    }

    public static Drawable getDrawable(@DrawableRes int resId) {
        return ContextCompat.getDrawable(currentContext(), resId);
    }

    public static String readAsset(String name) throws IOException {
        return AssetUtils.readAsset(currentContext(), name);
    }
}
