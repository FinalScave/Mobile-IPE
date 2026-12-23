package com.rapid.program.impl.js;

import com.rapid.framework.program.js.JSDescriptor;
import com.rapid.framework.program.js.JSProgram;
import com.rapid.framework.program.js.JSRuntime;

/**
 * Created by Scave on 2024/10/23
 */
public class JSProgramImpl implements JSProgram {
    private JSRuntime runtime;

    @Override
    public final void attachJsRuntime(JSRuntime runtime) {
        this.runtime = runtime;
    }

    @Override
    public void onInit(JSDescriptor descriptor) {
        try {
            runtime.callFunction("onInit", descriptor);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void activate() {
        try {
            runtime.callFunction("activate");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public boolean deactivate() {
        Object res = null;
        try {
            res = runtime.callFunction("deactivate");
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (res == null) {
            return false;
        }
        return (boolean) res;
    }

    @Override
    public void onInstall() {
        try {
            runtime.callFunction("onInstall");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onUninstall() {
        try {
            runtime.callFunction("onUninstall");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
