package com.rapid.api.project.toolchain.android.r8;

import com.rapid.api.project.toolchain.Tool;

/**
 * R8编译器接口
 */
public interface R8Compiler extends Tool {
    /**
     * 执行R8编译生成DEX
     * @param params R8编译参数
     * @param callback 执行日志输出回调
     * @return 返回是否编译成功
     */
    boolean compile(R8CompileParams params, OnExecutionCallback callback);
}
