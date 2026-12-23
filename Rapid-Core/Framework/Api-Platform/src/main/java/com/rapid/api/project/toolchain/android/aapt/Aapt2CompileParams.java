package com.rapid.api.project.toolchain.android.aapt;

import java.util.Collection;

/**
 * AAPT2编译参数
 */
public class Aapt2CompileParams {
    /**
     * 编译选项
     * 如--no-crunch等
     */
    public String[] options;
    /**
     * 编译后的flat文件输出目录
     */
    public String flatOutputDirPath;
    /**
     * 欲编译的res资源文件集
     */
    public Collection<String> sourcePaths;
}
