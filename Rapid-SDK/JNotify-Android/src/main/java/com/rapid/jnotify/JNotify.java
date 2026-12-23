package com.rapid.jnotify;

import com.rapid.jnotify.android.ANotifyAdapter;
import com.rapid.jnotify.android.ANotify;

public class JNotify {
    public static final int FILE_CREATED = 0x1;
    public static final int FILE_DELETED = 0x2;
    public static final int FILE_MODIFIED = 0x4;
    public static final int FILE_RENAMED = 0x8;
    public static final int FILE_ANY = FILE_CREATED | FILE_DELETED | FILE_MODIFIED | FILE_RENAMED;

    private static IJNotify _instance;
    private static volatile boolean active;

    public static void init(Observer observer) {
        try {
            _instance = new ANotifyAdapter();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        ANotify.registerObserver(observer);
    }

    public static int addWatch(String path, int mask, boolean watchSubtree, JNotifyListener listener) throws JNotifyException {
        return _instance.addWatch(path, mask, watchSubtree, listener);
    }

    public static boolean removeWatch(int watchId) throws JNotifyException {
        return _instance.removeWatch(watchId);
    }

    public static void enable() {
        active = true;
    }

    public static void disable() {
        active = false;
    }

    public static boolean isActive() {
        return active;
    }
}
