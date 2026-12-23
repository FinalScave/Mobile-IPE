package com.rapid.api.project.toolchain.android.proguard;

import com.rapid.api.project.toolchain.Binary;
import com.rapid.api.project.toolchain.Installable;
import com.rapid.api.project.toolchain.Tool;

public interface Proguard extends Tool, Installable {
    /**
     * 根据混淆文件名称获取指定的混淆规则文件
     * @param name 文件名称
     */
    String getRulePath(String name);

    /**
     * 执行Proguard 混淆
     * @param params 执行参数
     * @param callback 输出回调
     * @return 返回是否执行成功
     */
    boolean runProguard(ProguardParams params, Binary.OnExecutionCallback callback);
}
