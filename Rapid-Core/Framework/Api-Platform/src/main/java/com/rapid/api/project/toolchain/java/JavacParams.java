package com.rapid.api.project.toolchain.java;

import java.util.Collection;
import java.util.List;

/**
 * Java编译器编译参数类
 */
public class JavacParams {
    /**
     * -source
     */
    public String sourceVersion;
    /**
     * -target
     */
    public String targetVersion;
    /**
     * 需要编译的文件
     */
    public Collection<String> inputJavaFiles;
    /**
     * -bootclasspath
     */
    public Collection<String> bootClassPaths;
    /**
     * -cp
     */
    public Collection<String> classPaths;
    /**
     * -d
     */
    public String outputPath;
    /**
     * 额外的编译参数
     */
    public String[] options;
}
