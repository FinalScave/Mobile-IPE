package com.rapid.framework.program.android;

import android.content.pm.ActivityInfo;
import android.content.pm.PackageInfo;
import android.content.pm.ResolveInfo;
import android.content.pm.ServiceInfo;
import android.content.res.AssetManager;
import android.content.res.Resources;

import com.rapid.framework.program.android.app.PluginApplication;

import java.util.Collection;
import java.util.List;

/**
 * 插件描述符接口
 * @author Scave
 */
public interface DvmPluginDescriptor extends com.rapid.framework.program.jvm.PluginDescriptor {

    PluginApplication getApplication();

    AssetManager getAssetManager();

    Resources getResources();

    ActivityInfo findActivityByClassNameFromPkg(String actName);

    ActivityInfo findActivityByClassName(String actName);

    ActivityInfo findActivityByAction(String action);

    ActivityInfo findReceiverByClassName(String className);

    ServiceInfo findServiceByClassName(String className);

    ServiceInfo findServiceByAction(String action);

    void addActivity(ResolveInfo activity);

    void addReceiver(ResolveInfo receiver);

    void addService(ResolveInfo service);

    PackageInfo getPackageInfo();

    Collection<ResolveInfo> getActivities();

    List<ResolveInfo> getServices();

    List<ResolveInfo> getReceivers();

    List<ResolveInfo> getProviders();
}
