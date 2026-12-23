package com.rapid.api.project.toolchain.android.zipalign;

public class ZipAlignParams {
    /**
     * 对齐的字节长度
     */
    public String alignByteLength = "4";
    /**
     * 输入Apk路径
     */
    public String inputApkPath;
    /**
     * 输出Apk路径
     */
    public String outputApkPath;
    /**
     * 附加命令
     */
    public String command;
}
