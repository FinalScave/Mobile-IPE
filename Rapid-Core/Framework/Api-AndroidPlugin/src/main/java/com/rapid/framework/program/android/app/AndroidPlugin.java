package com.rapid.framework.program.android.app;

import com.rapid.framework.ContextFramework;
import com.rapid.framework.Rapid;
import com.rapid.framework.data.Key;
import com.rapid.framework.service.Service;

/**
 * 插件基础类
 * @author Scave
 */
public abstract class AndroidPlugin extends PluginApplication {

    public ContextFramework getFramework() {
        return Rapid.getInstance();
    }

    public <T extends Service> T getService(Key<T> key) {
        return getFramework().getService(key);
    }

    public <T> T getData(Key<T> key) {
        return getFramework().getData(key);
    }
}
