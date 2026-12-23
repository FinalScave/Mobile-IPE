package com.rapid.framework.program.android.app;

import android.app.Application;
import android.content.Context;
import android.content.res.AssetManager;
import android.content.res.Resources;
import android.net.Uri;

import com.rapid.framework.program.android.DvmPlugin;
import com.rapid.framework.program.android.DvmPluginDescriptor;
import com.rapid.framework.annotation.Internal;

/**
 * 插件基础类
 * @author Scave
 */
public abstract class PluginApplication extends Application implements DvmPlugin {

    private transient AssetManager mAsset;
    private transient Resources mResources;

    @Override
    public void onInit(DvmPluginDescriptor descriptor) {

    }

    @Override
    public void activate() {

    }

    @Override
    public boolean deactivate() {
        return false;
    }

    @Override
    public void onInstall() { }

    @Override
    public void onUninstall() { }

    @Override
    public void onUiVisible() {

    }

    @Override
    public void openByUri(Uri uri) {

    }

    @Internal
    @Override
    public final void attachBaseContext(Context base) {
        super.attachBaseContext(base);
    }

    @Internal
    public final void setAssets(AssetManager asset) {
        this.mAsset = asset;
    }

    @Internal
    public final void setResources(Resources resources) {
        this.mResources = resources;
    }

    @Internal
    @Override
    public final AssetManager getAssets() {
        return mAsset;
    }

    @Internal
    @Override
    public final Resources getResources() {
        return mResources;
    }
}
