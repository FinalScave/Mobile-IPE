package com.rapid.program.impl.js.x5.module;

import android.content.Context;

import com.rapid.boot.annotation.JSModule;

@JSModule
public class Toast extends Module {
    public Toast(Context applicationContext) {
        super(applicationContext);
    }

    public void show(String message) {
        show(message, false);
    }

    public void show(String message, boolean longTimeShow) {
        android.widget.Toast.makeText(applicationContext, message, longTimeShow ? 1 : 0).show();
    }
}
