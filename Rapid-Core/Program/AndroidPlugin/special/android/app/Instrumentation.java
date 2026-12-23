package android.app;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.os.IBinder;
import android.view.KeyEvent;
import android.view.MotionEvent;

public class Instrumentation {
    public Instrumentation() {
    }

    public void onCreate(Bundle var1) {
    }

    public void start() {
    }

    public void onStart() {
    }

    public boolean onException(Object var1, Throwable var2) {
        return false;
    }

    public void sendStatus(int var1, Bundle var2) {
    }

    public void finish(int var1, Bundle var2) {
    }

    public void setAutomaticPerformanceSnapshots() {
    }

    public void startPerformanceSnapshot() {
    }

    public void endPerformanceSnapshot() {
    }

    public void onDestroy() {
    }

    public Context getContext() {
        return null;
    }

    public ComponentName getComponentName() {
        return null;
    }

    public Context getTargetContext() {
        return null;
    }

    public boolean isProfiling() {
        return false;
    }

    public void startProfiling() {
    }

    public void stopProfiling() {
    }

    public void setInTouchMode(boolean var1) {
    }

    public void waitForIdle(Runnable var1) {
    }

    public void waitForIdleSync() {
    }

    public void runOnMainSync(Runnable var1) {
    }

    public Activity startActivitySync(Intent var1) {
        return null;
    }

    public void addMonitor(Instrumentation.ActivityMonitor var1) {
    }

    public Instrumentation.ActivityMonitor addMonitor(IntentFilter var1, Instrumentation.ActivityResult var2, boolean var3) {
        return null;
    }

    public Instrumentation.ActivityMonitor addMonitor(String var1, Instrumentation.ActivityResult var2, boolean var3) {
        return null;
    }

    public boolean checkMonitorHit(Instrumentation.ActivityMonitor var1, int var2) {
        return false;
    }

    public Activity waitForMonitor(Instrumentation.ActivityMonitor var1) {
        return null;
    }

    public Activity waitForMonitorWithTimeout(Instrumentation.ActivityMonitor var1, long var2) {
        return null;
    }

    public void removeMonitor(Instrumentation.ActivityMonitor var1) {
    }

    public boolean invokeMenuActionSync(Activity var1, int var2, int var3) {
        return false;
    }

    public boolean invokeContextMenuAction(Activity var1, int var2, int var3) {
        return false;
    }

    public void sendStringSync(String var1) {
    }

    public void sendKeySync(KeyEvent var1) {
    }

    public void sendKeyDownUpSync(int var1) {
    }

    public void sendCharacterSync(int var1) {
    }

    public void sendPointerSync(MotionEvent var1) {
    }

    public void sendTrackballEventSync(MotionEvent var1) {
    }

    public Application newApplication(ClassLoader var1, String var2, Context var3) throws InstantiationException, IllegalAccessException, ClassNotFoundException {
        return null;
    }

    public void callApplicationOnCreate(Application var1) {
    }

    public Activity newActivity(Class<?> var1, Context var2, IBinder var3, Application var4, Intent var5, ActivityInfo var6, CharSequence var7, Activity var8, String var9, Object var10) throws InstantiationException, IllegalAccessException {
        return null;
    }

    public Activity newActivity(ClassLoader var1, String var2, Intent var3) throws InstantiationException, IllegalAccessException, ClassNotFoundException {
        return null;
    }

    public void callActivityOnCreate(Activity var1, Bundle var2) {
    }

    public void callActivityOnDestroy(Activity var1) {
    }

    public void callActivityOnRestoreInstanceState(Activity var1, Bundle var2) {
    }

    public void callActivityOnPostCreate(Activity var1, Bundle var2) {
    }

    public void callActivityOnNewIntent(Activity var1, Intent var2) {
    }

    public void callActivityOnStart(Activity var1) {
    }

    public void callActivityOnRestart(Activity var1) {
    }

    public void callActivityOnResume(Activity var1) {
    }

    public void callActivityOnStop(Activity var1) {
    }

    public void callActivityOnSaveInstanceState(Activity var1, Bundle var2) {
    }

    public void callActivityOnPause(Activity var1) {
    }

    public void callActivityOnUserLeaving(Activity var1) {
    }

    public void startAllocCounting() {
    }

    public void stopAllocCounting() {
    }

    public Bundle getAllocCounts() {
        return null;
    }

    public Bundle getBinderCounts() {
        return null;
    }

    public UiAutomation getUiAutomation() {
        return null;
    }

    public Instrumentation.ActivityResult execStartActivity(Context var1, IBinder var2, IBinder var3, Activity var4, Intent var5, int var6) {
        return null;
    }

    public Instrumentation.ActivityResult execStartActivity(Context var1, IBinder var2, IBinder var3, Activity var4, Intent var5, int var6, Bundle var7) {
        return null;
    }

    public Instrumentation.ActivityResult execStartActivity(Context var1, IBinder var2, IBinder var3, Fragment var4, Intent var5, int var6) {
        return null;
    }

    public Instrumentation.ActivityResult execStartActivity(Context var1, IBinder var2, IBinder var3, Fragment var4, Intent var5, int var6, Bundle var7) {
        return null;
    }

    public static final class ActivityResult {
        public ActivityResult() {
        }
    }

    protected static final class ActivityMonitor {
        protected ActivityMonitor() {
        }
    }
}
