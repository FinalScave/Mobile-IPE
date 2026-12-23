package com.rapid.api.project.toolchain.android.manifest;

import java.io.File;
import java.util.Map;

public class ManifestMergeParams {
    /**
     * 项目的主清单文件
     */
    public File mainManifestFile;
    /**
     * 要合并的清单文件
     */
    public File[] libraryManifestFiles;
    /**
     * 占位符替换表，如 ${applicationId} 替换为 包名
     */
    public Map<String, String> placeholders;
    /**
     * 强制将包名覆盖为当前指定值
     */
    public String overridePackage;
    /**
     * 强制将版本号覆盖为当前指定值
     */
    public String overrideVersionCode;
    /**
     * 强制将版本名称覆盖为当前指定值
     */
    public String overrideVersionName;
    /**
     * 强制将minSdkVersion覆盖为当前指定值
     */
    public String overrideMinSdk;
    /**
     * 强制将targetSdkVersion覆盖为当前指定值
     */
    public String overrideTargetSdk;
    /**
     * 合并后的清单文件
     */
    public File mergedManifestFile;
}
