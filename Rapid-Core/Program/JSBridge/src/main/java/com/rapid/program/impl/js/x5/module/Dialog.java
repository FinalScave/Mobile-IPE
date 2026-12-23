package com.rapid.program.impl.js.x5.module;

import android.content.Context;

import com.qiplat.open.ui.widget.dialog.QiBottomDialog;
import com.rapid.api.Platform;
import com.rapid.boot.annotation.JSModule;

@JSModule
public class Dialog extends Module {
    public Dialog(Context applicationContext) {
        super(applicationContext);
    }

    public void show(String title, String content) {
        QiBottomDialog.show(Platform.getActivity(), title, content);
    }
}
