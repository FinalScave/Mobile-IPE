package com.rapid.program.impl.android.delegate;

import android.app.ActivityThread;
import android.app.Application;
import android.app.Instrumentation;

import com.rapid.util.reflect.Reflect;

/**
 * @author Scave
 */
public final class DelegateActivityThread {

    private static DelegateActivityThread INSTANCE = new DelegateActivityThread();

    private Reflect activityThreadReflect;

    public DelegateActivityThread() {
        activityThreadReflect = Reflect.on(ActivityThread.currentActivityThread());
    }

    public static DelegateActivityThread getInstance() {
        return INSTANCE;
    }

    public Application getInitialApplication() {
        return activityThreadReflect.get("mInitialApplication");
    }

    public Instrumentation getInstrumentation() {
        return activityThreadReflect.get("mInstrumentation");
    }

    public void setInstrumentation(Instrumentation newInstrumentation) {
        activityThreadReflect.set("mInstrumentation", newInstrumentation);
    }

}
