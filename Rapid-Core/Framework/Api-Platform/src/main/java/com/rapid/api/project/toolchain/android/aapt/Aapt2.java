package com.rapid.api.project.toolchain.android.aapt;

import com.rapid.api.project.toolchain.Binary;

public interface Aapt2 extends Binary {
    /**
     * 执行AAPT2编译过程
     *
     * @param params   AAPT2编译参数
     * @param callback 运行时输出回调
     * @return 返回exitCode
     */
    int compile(Aapt2CompileParams params, OnExecutionCallback callback);

    /**
     * 执行AAPT2链接资源
     *
     * @param params   AAPT2链接参数
     * @param callback 运行时输出回调
     * @return 返回exitCode
     */
    int link(Aapt2LinkParams params, OnExecutionCallback callback);
}
