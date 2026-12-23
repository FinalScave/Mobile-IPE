package com.rapid.program.impl.js.x5.module;

import android.content.Context;

public abstract class Module {
    protected final Context applicationContext;

    public Module(Context applicationContext) {
        this.applicationContext = applicationContext;
    }
}
