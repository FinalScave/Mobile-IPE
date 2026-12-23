package studio.java.base.util;

import android.app.Activity;
import android.content.Context;

import com.rapid.api.Platform;
import com.rapid.api.ext.plugin.AndroidPlugins;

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

}
