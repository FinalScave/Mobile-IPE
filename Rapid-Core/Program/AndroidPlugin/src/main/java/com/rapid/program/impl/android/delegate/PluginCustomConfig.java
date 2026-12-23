package com.rapid.program.impl.android.delegate;

import com.rapid.program.impl.android.callback.ActivityLifeCycleCallback;
import com.rapid.program.impl.android.dynamic.ActivitySelector;
import com.rapid.program.impl.android.dynamic.DefaultActivitySelector;

public class PluginCustomConfig {
    /**
     * Activity生命周期监听器
     */
    private ActivityLifeCycleCallback lifeCycleCallback;
    /**
     * Activity选择器
     */
    private ActivitySelector activitySelector = DefaultActivitySelector.getDefault();
    /**
     * 插件的Activity所对应插件表
     */
    //private final Map<String, PluginWrapper> activityParents = new HashMap<>();


    public PluginCustomConfig() {
        /*DelegateActivityThread delegateActivityThread = DelegateActivityThread.getInstance();
        Instrumentation originInstrumentation = delegateActivityThread.getInstrumentation();
        if (!(originInstrumentation instanceof PluginInstrumentation)) {
            PluginInstrumentation pluginInstrumentation = new PluginInstrumentation(originInstrumentation);
            delegateActivityThread.setInstrumentation(pluginInstrumentation);
        }*/
    }

    public ActivityLifeCycleCallback getLifeCycleCallback() {
        return lifeCycleCallback;
    }

    public void setLifeCycleCallback(ActivityLifeCycleCallback lifeCycleCallback) {
        this.lifeCycleCallback = lifeCycleCallback;
    }

    public ActivitySelector getActivitySelector() {
        return activitySelector;
    }

    public void setActivitySelector(ActivitySelector activitySelector) {
        this.activitySelector = activitySelector;
    }
}
