package com.rapid.api.project.toolchain.java;

import com.rapid.api.project.toolchain.Tool;

import java.util.List;

public interface JavaCompiler extends Tool {
    /**
     * 获取编译器版本
     * @return 编译器版本
     */
    String getCompilerVersion();

    /**
     * 执行Javac编译
     * @param params 编译参数
     * @param callback 日志输出
     * @return 返回是否编译成功
     */
    boolean compile(JavacParams params, OnExecutionCallback callback);
}
