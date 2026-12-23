package com.rapid.toolchain.java;

import android.content.Context;

import com.rapid.api.Platform;
import com.rapid.api.ext.file.PublicPath;
import com.rapid.api.project.toolchain.java.JavaSdk;
import com.rapid.util.android.AssetUtils;

import java.io.File;
import java.io.IOException;

public class DefaultJavaSdk implements JavaSdk {
    @Override
    public boolean isInstalled(Context context) {
        return getSdkInstallDir().exists();
    }

    @Override
    public void install(Context context) throws IOException {
        String sdkDirPath = getSdkInstallDir().getPath();
        AssetUtils.unZipAssetsFolder(context, "toolchain/java/java-sdk.zip", sdkDirPath);
    }

    @Override
    public String getJavaJarPath() {
        return getSdkInstallDir().getPath() + File.separator + "java.jar";
    }

    @Override
    public String getLambdaCorePath() {
        return getSdkInstallDir().getPath() + File.separator + "core-lambda-stubs.jar";
    }

    private File getSdkInstallDir() {
        String resDirPath = Platform.getSystemPath().getPublicPath(PublicPath.RESOURCES);
        return new File(resDirPath, "Java/Sdk/default");
    }
}
