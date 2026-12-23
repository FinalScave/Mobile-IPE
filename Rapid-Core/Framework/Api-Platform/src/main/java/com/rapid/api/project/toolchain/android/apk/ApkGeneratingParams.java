package com.rapid.api.project.toolchain.android.apk;

import com.rapid.api.project.toolchain.android.signer.KeyStoreParams;
import com.rapid.framework.annotation.Desc;

import java.io.File;
import java.util.List;
import java.util.Map;

public class ApkGeneratingParams {
    /**
     * V1签名证书
     */
    public KeyStoreParams keyStoreParams;
    /**
     * dex文件
     */
    public List<File> dexFiles;
    /**
     * jar包资源文件夹
     */
    public List<File> jarResDirs;
    /**
     * 动态库表，格式：(架构 to List<so文件>)，如：
     * "arm64-v8a" to [libaaa.so, libbbb.so]
     */
    public Map<@Desc("Architecture") String, @Desc("So Files") List<File>> nativeLibs;
    /**
     * aapt链接生成的apk
     */
    public File resApkFile;
    /**
     * Apk输出路径
     */
    public File apkOutputFile;
}
