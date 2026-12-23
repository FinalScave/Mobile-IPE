package com.rapid.program.impl.js.x5.module;

import android.content.Context;

import com.rapid.api.Platform;
import com.rapid.api.framework.common.command.Arguments;
import com.rapid.boot.annotation.JSModule;

@JSModule
public class Command extends Module {
    public Command(Context applicationContext) {
        super(applicationContext);
    }

    public void execute(String id, String jsonArgs) {
        Platform.executeCommand(id, Arguments.fromJson(jsonArgs));
    }
}
