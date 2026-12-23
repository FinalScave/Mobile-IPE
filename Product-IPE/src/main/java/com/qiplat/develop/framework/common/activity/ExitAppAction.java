package com.qiplat.develop.framework.common.activity;

import android.app.Activity;
import android.os.Process;

import com.rapid.api.Platform;
import com.rapid.api.component.page.AnimActionablePage;
import com.rapid.framework.action.Action0;
import com.rapid.framework.action.AbstractAction;

public class ExitAppAction extends AbstractAction implements Action0 {

    @Override
    public void perform() {
        Activity activity = Platform.getActivity();
        if (activity instanceof AnimActionablePage) {
            ((AnimActionablePage) activity).mFinish();
        } else {
            activity.finish();
        }
        Process.killProcess(Process.myPid());
    }
}
