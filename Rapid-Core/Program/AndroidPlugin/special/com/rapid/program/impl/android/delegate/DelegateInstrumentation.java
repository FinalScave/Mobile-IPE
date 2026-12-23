package com.rapid.program.impl.android.delegate;

import android.app.Activity;
import android.app.Application;
import android.app.Fragment;
import android.app.Instrumentation;
import android.app.UiAutomation;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.os.IBinder;
import android.view.KeyEvent;
import android.view.MotionEvent;

public class DelegateInstrumentation extends Instrumentation {
    private Instrumentation mBase;

    public DelegateInstrumentation(Instrumentation var1) {
        this.mBase = var1;
    }

    @Override
    public void onCreate(Bundle bundle) {
        this.mBase.onCreate(bundle);
    }

    @Override
    public void start() {
        this.mBase.start();
    }

    @Override
    public void onStart() {
        this.mBase.onStart();
    }

    @Override
    public boolean onException(Object obj, Throwable e) {
        return this.mBase.onException(obj, e);
    }

    @Override
    public void sendStatus(int status, Bundle bundle) {
        this.mBase.sendStatus(status, bundle);
    }

    @Override
    public void finish(int status, Bundle bundle) {
        this.mBase.finish(status, bundle);
    }

    @Override
    public void setAutomaticPerformanceSnapshots() {
        this.mBase.setAutomaticPerformanceSnapshots();
    }

    @Override
    public void startPerformanceSnapshot() {
        this.mBase.startPerformanceSnapshot();
    }

    @Override
    public void endPerformanceSnapshot() {
        this.mBase.endPerformanceSnapshot();
    }

    @Override
    public void onDestroy() {
        this.mBase.onDestroy();
    }

    @Override
    public Context getContext() {
        return this.mBase.getContext();
    }

    @Override
    public ComponentName getComponentName() {
        return this.mBase.getComponentName();
    }

    @Override
    public Context getTargetContext() {
        return this.mBase.getTargetContext();
    }

    @Override
    public boolean isProfiling() {
        return this.mBase.isProfiling();
    }

    @Override
    public void startProfiling() {
        this.mBase.startProfiling();
    }

    @Override
    public void stopProfiling() {
        this.mBase.stopProfiling();
    }

    @Override
    public void setInTouchMode(boolean inTouch) {
        this.mBase.setInTouchMode(inTouch);
    }

    @Override
    public void waitForIdle(Runnable runnable) {
        this.mBase.waitForIdle(runnable);
    }

    @Override
    public void waitForIdleSync() {
        this.mBase.waitForIdleSync();
    }

    @Override
    public void runOnMainSync(Runnable runnable) {
        this.mBase.runOnMainSync(runnable);
    }

    @Override
    public Activity startActivitySync(Intent intent) {
        return this.mBase.startActivitySync(intent);
    }

    @Override
    public void addMonitor(ActivityMonitor monitor) {
        this.mBase.addMonitor(monitor);
    }

    @Override
    public ActivityMonitor addMonitor(IntentFilter var1, ActivityResult var2, boolean var3) {
        return this.mBase.addMonitor(var1, var2, var3);
    }

    @Override
    public ActivityMonitor addMonitor(String var1, ActivityResult var2, boolean var3) {
        return this.mBase.addMonitor(var1, var2, var3);
    }

    @Override
    public boolean checkMonitorHit(ActivityMonitor var1, int var2) {
        return this.mBase.checkMonitorHit(var1, var2);
    }

    @Override
    public Activity waitForMonitor(ActivityMonitor var1) {
        return this.mBase.waitForMonitor(var1);
    }

    @Override
    public Activity waitForMonitorWithTimeout(ActivityMonitor var1, long var2) {
        return this.mBase.waitForMonitorWithTimeout(var1, var2);
    }

    @Override
    public void removeMonitor(ActivityMonitor var1) {
        this.mBase.removeMonitor(var1);
    }

    @Override
    public boolean invokeMenuActionSync(Activity var1, int var2, int var3) {
        return this.mBase.invokeMenuActionSync(var1, var2, var3);
    }

    @Override
    public boolean invokeContextMenuAction(Activity var1, int var2, int var3) {
        return this.mBase.invokeContextMenuAction(var1, var2, var3);
    }

    @Override
    public void sendStringSync(String var1) {
        this.mBase.sendStringSync(var1);
    }

    @Override
    public void sendKeySync(KeyEvent var1) {
        this.mBase.sendKeySync(var1);
    }

    @Override
    public void sendKeyDownUpSync(int var1) {
        this.mBase.sendKeyDownUpSync(var1);
    }

    @Override
    public void sendCharacterSync(int var1) {
        this.mBase.sendCharacterSync(var1);
    }

    @Override
    public void sendPointerSync(MotionEvent var1) {
        this.mBase.sendPointerSync(var1);
    }

    @Override
    public void sendTrackballEventSync(MotionEvent var1) {
        this.mBase.sendTrackballEventSync(var1);
    }

    @Override
    public Application newApplication(ClassLoader var1, String var2, Context var3) throws InstantiationException, IllegalAccessException, ClassNotFoundException {
        return this.mBase.newApplication(var1, var2, var3);
    }

    @Override
    public void callApplicationOnCreate(Application var1) {
        this.mBase.callApplicationOnCreate(var1);
    }

    @Override
    public Activity newActivity(Class<?> var1, Context var2, IBinder var3, Application var4, Intent var5, ActivityInfo var6, CharSequence var7, Activity var8, String var9, Object var10) throws InstantiationException, IllegalAccessException {
        return this.mBase.newActivity(var1, var2, var3, var4, var5, var6, var7, var8, var9, var10);
    }

    @Override
    public Activity newActivity(ClassLoader var1, String var2, Intent var3) throws InstantiationException, IllegalAccessException, ClassNotFoundException {
        return this.mBase.newActivity(var1, var2, var3);
    }

    @Override
    public void callActivityOnCreate(Activity var1, Bundle var2) {
        this.mBase.callActivityOnCreate(var1, var2);
    }

    @Override
    public void callActivityOnDestroy(Activity var1) {
        this.mBase.callActivityOnDestroy(var1);
    }

    @Override
    public void callActivityOnRestoreInstanceState(Activity var1, Bundle var2) {
        this.mBase.callActivityOnRestoreInstanceState(var1, var2);
    }

    @Override
    public void callActivityOnPostCreate(Activity var1, Bundle var2) {
        this.mBase.callActivityOnPostCreate(var1, var2);
    }

    @Override
    public void callActivityOnNewIntent(Activity var1, Intent var2) {
        this.mBase.callActivityOnNewIntent(var1, var2);
    }

    @Override
    public void callActivityOnStart(Activity var1) {
        this.mBase.callActivityOnStart(var1);
    }

    @Override
    public void callActivityOnRestart(Activity var1) {
        this.mBase.callActivityOnRestart(var1);
    }

    @Override
    public void callActivityOnResume(Activity var1) {
        this.mBase.callActivityOnResume(var1);
    }

    @Override
    public void callActivityOnStop(Activity var1) {
        this.mBase.callActivityOnStop(var1);
    }

    @Override
    public void callActivityOnSaveInstanceState(Activity var1, Bundle var2) {
        this.mBase.callActivityOnSaveInstanceState(var1, var2);
    }

    @Override
    public void callActivityOnPause(Activity var1) {
        this.mBase.callActivityOnPause(var1);
    }

    @Override
    public void callActivityOnUserLeaving(Activity var1) {
        this.mBase.callActivityOnUserLeaving(var1);
    }

    @Override
    public void startAllocCounting() {
        this.mBase.startAllocCounting();
    }

    @Override
    public void stopAllocCounting() {
        this.mBase.stopAllocCounting();
    }

    @Override
    public Bundle getAllocCounts() {
        return this.mBase.getAllocCounts();
    }

    @Override
    public Bundle getBinderCounts() {
        return this.mBase.getBinderCounts();
    }

    @Override
    public UiAutomation getUiAutomation() {
        return this.mBase.getUiAutomation();
    }

    @Override
    public ActivityResult execStartActivity(Context var1, IBinder var2, IBinder var3, Fragment var4, Intent var5, int var6) {
        return this.mBase.execStartActivity(var1, var2, var3, var4, var5, var6);
    }

    @Override
    public ActivityResult execStartActivity(Context var1, IBinder var2, IBinder var3, Fragment var4, Intent var5, int var6, Bundle var7) {
        return this.mBase.execStartActivity(var1, var2, var3, var4, var5, var6, var7);
    }

    @Override
    public ActivityResult execStartActivity(Context var1, IBinder var2, IBinder var3, Activity var4, Intent var5, int var6) {
        return this.mBase.execStartActivity(var1, var2, var3, var4, var5, var6);
    }

    @Override
    public ActivityResult execStartActivity(Context var1, IBinder var2, IBinder var3, Activity var4, Intent var5, int var6, Bundle var7) {
        return this.mBase.execStartActivity(var1, var2, var3, var4, var5, var6, var7);
    }
}
