package com.rapid.toolchain.android.binary;

import android.content.Context;

import com.rapid.api.project.toolchain.LocalBinary;
import com.rapid.api.project.toolchain.android.aapt.Aapt2;
import com.rapid.api.project.toolchain.android.aapt.Aapt2CompileParams;
import com.rapid.api.project.toolchain.android.aapt.Aapt2LinkParams;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

public class LocalPrivateAapt2 extends LocalBinary implements Aapt2 {
    public LocalPrivateAapt2(Context context) {
        super(context.getApplicationInfo().nativeLibraryDir + "/libaapt2.so");
    }

    @Override
    public int compile(Aapt2CompileParams params, OnExecutionCallback callback) {
        List<String> commands = new ArrayList<>();
        commands.add("compile");
        if (params.options != null) {
            Collections.addAll(commands, params.options);
        }
        commands.add("-o");
        commands.add(params.flatOutputDirPath);
        commands.addAll(params.sourcePaths);
        return execute(commands, (level, line) -> {
            if (callback != null) {
                callback.onPrintLine(level, line);
            }
        });
    }

    @Override
    public int link(Aapt2LinkParams params, OnExecutionCallback callback) {
        List<String> aapt2Commands = new ArrayList<>();
        aapt2Commands.add("link");
        for (String flatFile : params.inputFlatFiles) {
            aapt2Commands.add("-R");
            aapt2Commands.add(flatFile);
        }
        aapt2Commands.add("-I");
        aapt2Commands.add(params.sdkPath);
        aapt2Commands.add("-o");
        aapt2Commands.add(params.outputApkPath);
        aapt2Commands.add("--manifest");
        aapt2Commands.add(params.inputManifestPath);
        if (params.outputRJavaDir != null && !params.outputRJavaDir.isEmpty()) {
            aapt2Commands.add("--java");
            aapt2Commands.add(params.outputRJavaDir);
        }
        if (params.outputProguardRuleDir != null) {
            aapt2Commands.add("--proguard");
            aapt2Commands.add(params.outputProguardRuleDir);
        }
        aapt2Commands.add("--min-sdk-version");
        aapt2Commands.add(params.minSdkVersion);
        aapt2Commands.add("--target-sdk-version");
        aapt2Commands.add(params.targetSdkVersion);
        aapt2Commands.add("--version-code");
        aapt2Commands.add(params.versionCode);
        aapt2Commands.add("--version-name");
        aapt2Commands.add(params.versionName);
        if (params.inputAssetsDirs != null) {
            for (String assetsDir : params.inputAssetsDirs) {
                aapt2Commands.add("-A");
                aapt2Commands.add(assetsDir);
            }
        }
        if (params.extraPackages != null && !params.extraPackages.isEmpty()) {
            StringBuilder extraPackages = new StringBuilder();
            Iterator<String> it = params.extraPackages.iterator();
            boolean notFirst = false;
            while (it.hasNext()) {
                if (notFirst) {
                    extraPackages.append(':').append(it.next());
                } else {
                    notFirst = true;
                    extraPackages.append(it.next());
                }
            }
            aapt2Commands.add("--extra-packages");
            aapt2Commands.add(extraPackages.toString());
        }
        if (params.outputSymbolPath != null && !params.outputSymbolPath.isEmpty()) {
            aapt2Commands.add("--output-text-symbols");
            aapt2Commands.add(params.outputSymbolPath);
        }
        if (params.emitIdsPath != null && !params.emitIdsPath.isEmpty()) {
            aapt2Commands.add("--emit-ids");
            aapt2Commands.add(params.emitIdsPath);
        }
        if (params.stableIdsPath != null && !params.stableIdsPath.isEmpty()) {
            aapt2Commands.add("--stable-ids");
            aapt2Commands.add(params.stableIdsPath);
        }
        if (params.staticLib) {
            aapt2Commands.add("--static-lib");
        }
        if (params.sharedLib) {
            aapt2Commands.add("--shared-lib");
        }
        if (params.packageId != null) {
            aapt2Commands.add("--package-id");
            aapt2Commands.add(params.packageId);
        }
        if (params.options != null) {
            Collections.addAll(aapt2Commands, params.options);
        }
        return execute(aapt2Commands, (level, line) -> {
            if (callback != null) {
                callback.onPrintLine(level, line);
            }
        });
    }
}
