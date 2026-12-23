package com.rapid.toolchain.android.sdk;

import android.content.Context;

import com.rapid.api.Platform;
import com.rapid.api.ext.file.PublicPath;
import com.rapid.api.project.toolchain.android.sdk.AndroidSdk;
import com.rapid.util.android.AssetUtils;
import com.rapid.util.zip.ZipUtils;

import java.io.File;
import java.io.IOException;

public class Android35Sdk implements AndroidSdk {
    @Override
    public boolean isInstalled(Context context) {
        return getSdkInstallDir().exists();
    }

    @Override
    public void install(Context context) throws IOException {
        String sdkDirPath = getSdkInstallDir().getPath();
        AssetUtils.unZipAssetsFolder(context, "toolchain/android/android-35.zip", sdkDirPath);
        ZipUtils.unzipFile(sdkDirPath + File.separator + "android-stubs-src.jar",
                sdkDirPath + File.separator + "android-stubs-src");
    }

    @Override
    public int getSdkVersion() {
        return 33;
    }

    @Override
    public String getAndroidJarPath() {
        return getSdkInstallDir().getPath() + File.separator + "android.jar";
    }

    @Override
    public String getAndroidStubJarPath() {
        return getSdkInstallDir().getPath() + File.separator + "android-stubs-src";
    }

    @Override
    public String getLambdaCorePath() {
        return getSdkInstallDir().getPath() + File.separator + "core-lambda-stubs.jar";
    }

    @Override
    public String getFrameworkAidlPath() {
        return getSdkInstallDir().getPath() + File.separator + "framework.aidl";
    }

    private File getSdkInstallDir() {
        String resDirPath = Platform.getSystemPath().getPublicPath(PublicPath.RESOURCES);
        return new File(resDirPath, "Android/Sdk/android-35-fix");
    }
}
