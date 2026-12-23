package com.rapid.api.project.toolchain.android.aapt;

import java.util.Collection;

public class Aapt2LinkParams {
    /**
     * -I指定的android.jar路径
     */
    public String sdkPath;

    /**
     * --min-sdk-version
     */
    public String minSdkVersion = "14";
    /**
     * --target-sdk-version
     */
    public String targetSdkVersion = "21";
    /**
     * --version-code
     */
    public String versionCode;
    /**
     * --version-name
     */
    public String versionName;
    /**
     * -R
     */
    public Collection<String> inputFlatFiles;
    /**
     * -A
     */
    public Collection<String> inputAssetsDirs;
    /**
     * --manifest
     */
    public String inputManifestPath;
    /**
     * -o
     */
    public String outputApkPath;
    /**
     * -java
     */
    public String outputRJavaDir;
    /**
     * --proguard
     */
    public String outputProguardRuleDir;
    /**
     * --extra-packages
     */
    public Collection<String> extraPackages;
    /**
     * --output-text-symbols指定的R.txt文件生成路径
     */
    public String outputSymbolPath;
    /**
     * --emit-ids 指定的id表输出文件
     */
    public String emitIdsPath;
    /**
     * --stable-ids 指定的id表文件
     */
    public String stableIdsPath;
    /**
     * --static-lib
     */
    public boolean staticLib = false;
    /**
     * --shared-lib
     */
    public boolean sharedLib = false;
    /**
     * --package-id
     */
    public String packageId;
    /**
     * 其他额外的参数
     */
    public String[] options;
}
