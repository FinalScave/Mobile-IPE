package com.rapid.api.project.toolchain.android.sdk;

import com.rapid.api.project.toolchain.Installable;
import com.rapid.api.project.toolchain.Tool;

/**
 * Android SDK接口
 */
public interface AndroidSdk extends Tool, Installable {
    /**
     * 获取SDK版本
     * @return SDK版本号
     */
    int getSdkVersion();

    /**
     * 获取android.jar路径
     */
    String getAndroidJarPath();

    /**
     * 获取android-stubs.jar路径
     */
    String getAndroidStubJarPath();

    /**
     * 获取core-lambda-stubs.jar路径
     */
    String getLambdaCorePath();

    /**
     * 获取framework.aidl路径
     */
    String getFrameworkAidlPath();
}
