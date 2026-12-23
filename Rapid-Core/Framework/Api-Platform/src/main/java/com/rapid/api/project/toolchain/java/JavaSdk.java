package com.rapid.api.project.toolchain.java;

import com.rapid.api.project.toolchain.Installable;
import com.rapid.api.project.toolchain.Tool;

/**
 * Java 控制台SDK接口
 */
public interface JavaSdk extends Tool, Installable {
    /**
     * 获取Java SDK路径
     */
    String getJavaJarPath();

    /**
     * 获取core-lambda-stubs.jar路径
     */
    String getLambdaCorePath();
}
