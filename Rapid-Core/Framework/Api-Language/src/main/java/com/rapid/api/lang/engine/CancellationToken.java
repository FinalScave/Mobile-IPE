package com.rapid.api.lang.engine;

import java.util.ArrayList;
import java.util.List;

public class CancellationToken {
    public volatile boolean isCancellationRequested;

    private final Object lock = new Object();
    private List<Runnable> callbacks;

    public void cancel() {
        List<Runnable> copiedCallbacks;
        synchronized (lock) {
            if (isCancellationRequested) {
                return;
            }
            isCancellationRequested = true;
            copiedCallbacks = callbacks;
            callbacks = null;
        }
        if (copiedCallbacks == null) {
            return;
        }
        for (Runnable callback : copiedCallbacks) {
            try {
                callback.run();
            } catch (Throwable ignore) {
            }
        }
    }

    public Subscription onCancel(Runnable callback) {
        if (callback == null) {
            return Subscription.NONE;
        }
        synchronized (lock) {
            if (!isCancellationRequested) {
                if (callbacks == null) {
                    callbacks = new ArrayList<>();
                }
                callbacks.add(callback);
                return () -> {
                    synchronized (lock) {
                        if (callbacks != null) {
                            callbacks.remove(callback);
                        }
                    }
                };
            }
        }
        return Subscription.NONE;
    }

    public interface Subscription {
        Subscription NONE = () -> {
        };

        void dispose();
    }
}
