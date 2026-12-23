package com.rapid.toolchain.android.binary;

import android.content.Context;

import com.rapid.api.project.toolchain.LocalBinary;
import com.rapid.api.project.toolchain.android.aidl.Aidl;
import com.rapid.api.project.toolchain.android.aidl.AidlCompileParams;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class LocalPrivateAidl extends LocalBinary implements Aidl {
    public LocalPrivateAidl(Context context) {
        super(context.getApplicationInfo().nativeLibraryDir + "/libaidl.so");
    }

    @Override
    public int compile(AidlCompileParams params, OnExecutionCallback callback) {
        List<String> aidlCommands = new ArrayList<>();
        aidlCommands.add("-p" + params.frameworkPath);
        aidlCommands.add("-o" + params.genDir);
        for (File file : params.aidlFiles) {
            aidlCommands.add("-I" + file.getPath());
        }
        for (File file : params.imports) {
            aidlCommands.add("-I" + file.getPath());
        }
        aidlCommands.add(params.command);
        List<String> processCommands = new ArrayList<>();
        for (File file : params.aidlFiles) {
            processCommands.clear();
            processCommands.addAll(aidlCommands);
            processCommands.add(file.getPath());
            int exitCode = execute(processCommands, (level, line) -> {
                if (callback != null) {
                    callback.onPrintLine(level, line);
                }
            });
            if (exitCode != 0) {
                return exitCode;
            }
        }
        return 0;
    }
}
