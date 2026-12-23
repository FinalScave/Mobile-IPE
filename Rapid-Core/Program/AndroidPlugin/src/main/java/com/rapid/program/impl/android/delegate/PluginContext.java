package com.rapid.program.impl.android.delegate;

import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.AssetManager;
import android.content.res.Resources;

import com.rapid.program.impl.android.constant.ServiceName;
import com.rapid.framework.program.android.DvmPluginWrapper;

/**
 * @author Scave
 */
public class PluginContext extends LayoutInflaterProxyContext {

    private final DvmPluginWrapper wrapper;

    public PluginContext(Context hostContext, DvmPluginWrapper wrapper) {
        super(hostContext);
        if (wrapper == null) {
            throw new IllegalStateException("Create a plugin context, but not given host context!");
        }
        this.wrapper = wrapper;
    }

    @Override
    public Resources getResources() {
        return wrapper.getDescriptor().getResources();
    }

    @Override
    public AssetManager getAssets() {
        return wrapper.getDescriptor().getAssetManager();
    }

    @Override
    public ClassLoader getClassLoader() {
        return wrapper.getDescriptor().getClassLoader();
    }

    @Override
    public Context getBaseContext() {
        return getBaseContextInner(super.getBaseContext());
    }

    private Context getBaseContextInner(Context baseContext) {
        Context realBaseContext = baseContext;
        while (realBaseContext instanceof ContextWrapper) {
            realBaseContext = ((ContextWrapper) realBaseContext).getBaseContext();
        }
        return realBaseContext;
    }

    @Override
    public Object getSystemService(String name) {
        switch (name) {
            case ServiceName.GET_HOST_CONTEXT:
                return super.getBaseContext();
            case ServiceName.GET_HOST_RESOURCE:
                return getResources();
            case ServiceName.GET_HOST_ASSETS:
                return getAssets();
            case ServiceName.GET_HOST_CLASS_LOADER:
                return getClassLoader();
            case ServiceName.GET_PLUGIN_DIR:
                return wrapper.getDescriptor().getProgramDir();
            case ServiceName.GET_PLUGIN_PKG_NAME:
                return wrapper.getModel().getId();
            case ServiceName.GET_PLUGIN_PKG_INFO:
                return wrapper.getDescriptor().getPackageInfo();
        }
        return super.getSystemService(name);
    }
}
