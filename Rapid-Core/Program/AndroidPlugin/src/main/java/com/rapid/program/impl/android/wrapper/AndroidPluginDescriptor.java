package com.rapid.program.impl.android.wrapper;

import android.content.pm.ActivityInfo;
import android.content.pm.PackageInfo;
import android.content.pm.ResolveInfo;
import android.content.pm.ServiceInfo;
import android.content.res.AssetManager;
import android.content.res.Resources;

import com.rapid.program.impl.jvm.wrapper.BasePluginDescriptor;
import com.rapid.framework.program.android.DvmPluginDescriptor;
import com.rapid.framework.program.android.app.PluginApplication;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 插件信息模型类
 * @author Scave
 */
public final class AndroidPluginDescriptor extends BasePluginDescriptor
        implements DvmPluginDescriptor {

    private transient PluginApplication application;
    private PackageInfo packageInfo;
    private Map<String, ResolveInfo> activities;
    private List<ResolveInfo> services;
    private List<ResolveInfo> receivers;
    private List<ResolveInfo> providers;
    private transient AssetManager assetManager;
    private transient Resources resources;

    @Override
    public ActivityInfo findActivityByClassNameFromPkg(String actName) {
        if (actName.startsWith(".")) {
            actName = application.getPackageName() + actName;
        }
        if (packageInfo.activities == null) {
            return null;
        }
        for (ActivityInfo act : packageInfo.activities) {
            if(act.name.equals(actName)){
                return act;
            }
        }
        return null;
    }

    @Override
    public ActivityInfo findActivityByClassName(String actName) {
        if (packageInfo.activities == null) {
            return null;
        }
        if (actName.startsWith(".")) {
            actName = application.getPackageName() + actName;
        }
        ResolveInfo act = activities.get(actName);
        if (act == null) {
            return null;
        }
        return act.activityInfo;
    }

    @Override
    public ActivityInfo findActivityByAction(String action) {
        if (activities == null || activities.isEmpty()) {
            return null;
        }

        for (ResolveInfo act : activities.values()) {
            if (act.filter != null && act.filter.hasAction(action)) {
                return act.activityInfo;
            }
        }
        return null;
    }

    @Override
    public ActivityInfo findReceiverByClassName(String className) {
        if (packageInfo.receivers == null) {
            return null;
        }
        for (ActivityInfo receiver : packageInfo.receivers) {
            if (receiver.name.equals(className)) {
                return receiver;
            }
        }
        return null;

    }
    @Override
    public ServiceInfo findServiceByClassName(String className) {
        if (packageInfo.services == null) {
            return null;
        }
        for (ServiceInfo service : packageInfo.services) {
            if (service.name.equals(className)) {
                return service;
            }
        }
        return null;

    }
    @Override
    public ServiceInfo findServiceByAction(String action) {
        if (services == null || services.isEmpty()) {
            return null;
        }
        for (ResolveInfo ser : services) {
            if (ser.filter != null && ser.filter.hasAction(action)) {
                return ser.serviceInfo;
            }
        }
        return null;
    }

    @Override
    public void addActivity(ResolveInfo activity) {
        if (activities == null) {
            activities = new HashMap<>(15);
        }
        fixActivityInfo(activity.activityInfo);
        activities.put(activity.activityInfo.name,activity);
    }

    @Override
    public void addReceiver(ResolveInfo receiver) {
        if (receivers == null) {
            receivers = new ArrayList<>();
        }
        receivers.add(receiver);
    }

    @Override
    public void addService(ResolveInfo service) {
        if (services == null) {
            services = new ArrayList<>();
        }
        services.add(service);
    }

    @Override
    public PackageInfo getPackageInfo() {
        return packageInfo;
    }

    public void setPackageInfo(PackageInfo packageInfo) {
        this.packageInfo = packageInfo;
        if (packageInfo.activities != null) {
            activities = new HashMap<String, ResolveInfo>(packageInfo.activities.length);
        }
    }

    @Override
    public Collection<ResolveInfo> getActivities() {
        if (activities == null) {
            return null;
        }
        return activities.values();
    }

    public void setActivities(Map<String, ResolveInfo> activities) {
        this.activities = activities;
    }

    @Override
    public List<ResolveInfo> getServices() {
        return services;
    }

    public void setServices(List<ResolveInfo> services) {
        this.services = services;
    }

    @Override
    public List<ResolveInfo> getReceivers() {
        return receivers;
    }

    public void setReceivers(List<ResolveInfo> receivers) {
        this.receivers = receivers;
    }

    @Override
    public List<ResolveInfo> getProviders() {
        return providers;
    }

    public void setProviders(List<ResolveInfo> providers) {
        this.providers = providers;
    }
    @Override
    public PluginApplication getApplication() {
        return application;
    }

    public void setApplication(PluginApplication application) {
        this.application = application;
    }

    @Override
    public AssetManager getAssetManager() {
        return assetManager;
    }

    public void setAssetManager(AssetManager assetManager) {
        this.assetManager = assetManager;
    }

    @Override
    public Resources getResources() {
        return resources;
    }

    public void setResources(Resources resources) {
        this.resources = resources;
    }

    private void fixActivityInfo(ActivityInfo activityInfo) {
        if (activityInfo != null) {
            if (activityInfo.name.startsWith(".")) {
                activityInfo.name = application.getPackageName() + activityInfo.name;
            }
        }
    }
}
