package com.rapid.api.project.toolchain.android.d8;

import com.rapid.api.project.toolchain.Tool;

/**
 * D8编译器接口
 */
public interface D8Compiler extends Tool {
    /**
     * 执行D8编译生成DEX
     * @param params D8编译参数
     * @param callback 执行日志输出回调
     * @return 返回是否编译成功
     */
    boolean compile(D8CompileParams params, OnExecutionCallback callback);
}
