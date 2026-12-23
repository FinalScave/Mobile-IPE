package com.rapid.api.project.toolchain.android.aidl;

import com.rapid.api.project.toolchain.Binary;

public interface Aidl extends Binary {
    /**
     * 执行AIDL编译过程
     *
     * @param params   AIDL编译参数
     * @param callback 运行时输出回调
     * @return 返回exitCode
     */
    int compile(AidlCompileParams params, OnExecutionCallback callback);
}
