package com.rapid.toolchain.android.proguard;

import android.content.Context;

import com.rapid.api.Platform;
import com.rapid.api.ext.file.PublicPath;
import com.rapid.api.logging.Diagnostic;
import com.rapid.api.logging.LogMessage;
import com.rapid.api.logging.OutputStreamLogger;
import com.rapid.api.logging.PrintListener;
import com.rapid.api.project.toolchain.Binary;
import com.rapid.api.project.toolchain.android.proguard.Proguard;
import com.rapid.api.project.toolchain.android.proguard.ProguardParams;
import com.rapid.util.android.AssetUtils;

import java.io.File;
import java.io.IOException;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

import proguard.ProGuard;

public class Proguard531 implements Proguard {
    @Override
    public boolean isInstalled(Context context) {
        return getRulesInstallDir().exists();
    }

    @Override
    public void install(Context context) throws IOException {
        String installPath = getRulesInstallDir().getPath();
        AssetUtils.unZipAssetsFolder(context, "toolchain/android/proguard-rules.zip", installPath);
    }

    @Override
    public String getRulePath(String name) {
        return getRulesInstallDir() + File.separator + name;
    }

    @Override
    public boolean runProguard(ProguardParams params, Binary.OnExecutionCallback callback) {
        OutputStreamLogger streamLogger = new OutputStreamLogger();
        streamLogger.setPrintListener(new PrintListener() {
            @Override
            public void onPrintMessage(LogMessage message) {
                callback.onPrintLine(LogLevel.INFO, message.getName() + ":" + message.getInfo());
            }

            @Override
            public void onPrintDiagnostic(Diagnostic diagnostic) {
            }

            @Override
            public void onPrintTrace(Throwable throwable) {
            }

            @Override
            public void onClearAll() {

            }
        });
        PrintStream printStream = new PrintStream(streamLogger);
        PrintStream originOut = System.out;
        PrintStream originErr = System.err;
        System.setOut(printStream);
        System.setErr(printStream);
        List<String> proguardCommands = new ArrayList<>();
        if (params.includes != null) {
            for (String str : params.includes) {
                proguardCommands.add("-include");
                proguardCommands.add(str);
            }
        }
        if (params.injars != null) {
            for (String str : params.injars) {
                proguardCommands.add("-injars");
                proguardCommands.add(str);
            }
        }
        if (params.libraryjars != null) {
            for (String str : params.libraryjars) {
                proguardCommands.add("-libraryjars");
                proguardCommands.add(str);
            }
        }
        proguardCommands.add("-outjars");
        proguardCommands.add(params.outjarsPath);
        proguardCommands.add("-printseeds");
        proguardCommands.add(params.printseeds);
        proguardCommands.add("-printusage");
        proguardCommands.add(params.printusage);
        proguardCommands.add("-printmapping");
        proguardCommands.add(params.printmapping);
        if (params.command != null) {
            proguardCommands.add(params.command);
        }
        try {
            ProGuard.main(proguardCommands.toArray(new String[0]));
        } catch (Exception e) {
            e.printStackTrace();
            callback.onPrintLine(LogLevel.ERROR, e.toString());
            return false;
        } finally {
            printStream.close();
            System.setOut(originOut);
            System.setErr(originErr);
        }
        return true;
    }

    private File getRulesInstallDir() {
        String resDirPath = Platform.getSystemPath().getPublicPath(PublicPath.RESOURCES);
        return new File(resDirPath, "Android/proguard-rules");
    }
}
