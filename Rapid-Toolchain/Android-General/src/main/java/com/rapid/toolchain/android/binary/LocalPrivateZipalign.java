package com.rapid.toolchain.android.binary;

import android.content.Context;

import com.rapid.api.project.toolchain.LocalBinary;
import com.rapid.api.project.toolchain.android.zipalign.Zipalign;
import com.rapid.api.project.toolchain.android.zipalign.ZipAlignParams;

import java.util.ArrayList;
import java.util.List;

public class LocalPrivateZipalign extends LocalBinary implements Zipalign {
    public LocalPrivateZipalign(Context context) {
        super(context.getApplicationInfo().nativeLibraryDir + "/libzipalign.so");
    }

    @Override
    public int alignApk(ZipAlignParams params, OnExecutionCallback callback) {
        List<String> zipalignCommands = new ArrayList<>();
        zipalignCommands.add(params.alignByteLength);
        zipalignCommands.add(params.inputApkPath);
        zipalignCommands.add(params.outputApkPath);
        if (params.command != null) {
            zipalignCommands.add(params.command);
        }
        return execute(zipalignCommands, (level, line) -> {
            if (callback != null) {
                callback.onPrintLine(level, line);
            }
        });
    }
}
