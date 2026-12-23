package com.qiplat.develop.framework;

import android.os.SystemClock;

import com.rapid.framework.annotation.Test;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

@Test
public final class GCWatcher {
    private static WeakReference<GCWatcherInternal> gcWatcherRef;
    private static List<GCListener> gcListeners = new ArrayList<>();
    private static final Object lock = new Object();
    private static long lastGCTime = SystemClock.uptimeMillis();

    private static final class GCWatcherInternal {
        @Override
        protected void finalize() throws Throwable {
            List<GCListener> tmpListeners;
            synchronized (lock) {
                tmpListeners = gcListeners;
                try {
                    long time = SystemClock.uptimeMillis() - lastGCTime;
                    Runtime runtime = Runtime.getRuntime();
                    long freeMemory = runtime.maxMemory() - runtime.totalMemory();
                    for (int i = 0; i < tmpListeners.size(); i++) {
                        if (tmpListeners.get(i) != null) {
                            tmpListeners.get(i).onGC(time, freeMemory);
                        }
                    }
                } catch (Throwable e){
                    e.printStackTrace();
                }
                lastGCTime = SystemClock.uptimeMillis();
                gcWatcherRef = new WeakReference<>(new GCWatcherInternal());
            }
        }
    }

    public static void addGCListener(GCListener listener) {
        synchronized (lock) {
            gcListeners.add(listener);
            if(gcWatcherRef == null) {
                gcWatcherRef = new WeakReference<>(new GCWatcherInternal());
            }
        }
    }

    public static void removeGCListener(GCListener listener) {
        synchronized (lock) {
            gcListeners.remove(listener);
            if(gcWatcherRef == null) {
                gcWatcherRef = new WeakReference<>(new GCWatcherInternal());
            }
        }
    }

    public interface GCListener {
        void onGC(long time, long freeMemory);
    }
}
