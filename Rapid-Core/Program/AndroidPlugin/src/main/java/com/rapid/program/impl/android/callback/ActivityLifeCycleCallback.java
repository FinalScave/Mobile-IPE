package com.rapid.program.impl.android.callback;

import android.app.Activity;

/**
 * 插件Activity的生命周期方法回调
 * @author Scave
 * 
 */
public interface ActivityLifeCycleCallback {

	void onCreate(String pluginId, Activity pluginAct);

	void onResume(String pluginId, Activity pluginAct);

	void onPause(String pluginId, Activity pluginAct);

	void onStart(String pluginId, Activity pluginAct);

	void onRestart(String pluginId, Activity pluginAct);

	void onStop(String pluginId, Activity pluginAct);

	void onDestroy(String pluginId, Activity pluginAct);

	// public boolean onBackPressed(String pluginId, Activity pluginAct);
}
