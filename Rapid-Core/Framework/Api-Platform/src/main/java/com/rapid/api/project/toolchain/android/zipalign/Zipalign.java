package com.rapid.api.project.toolchain.android.zipalign;

import com.rapid.api.project.toolchain.Binary;

public interface Zipalign extends Binary {
    /**
     * 执行Zipalign对齐
     * @param params 参数
     * @param callback 执行时输出回调
     * @return 返回exitCode
     */
    int alignApk(ZipAlignParams params, OnExecutionCallback callback);
}
