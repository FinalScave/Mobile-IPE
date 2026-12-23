package com.rapid.program.impl.android;

import android.content.Context;

import com.rapid.framework.program.ProgramValidator;

/**
 * 插件验证器
 */
public final class PluginValidator implements ProgramValidator {

    static {
        System.loadLibrary("Qiplat2");
    }

    public native boolean validate(Context context, String pluginPath);

    @Override
    public void validate(String path, OnProgramValidateListener listener) {

    }
}
