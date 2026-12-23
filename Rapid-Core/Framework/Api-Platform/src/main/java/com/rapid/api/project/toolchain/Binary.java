package com.rapid.api.project.toolchain;

import java.util.List;

/**
 * 二进制可执行文件接口
 */
public interface Binary extends Tool {
    /**
     * 执行二进制文件
     * @param args 参数
     * @param callback 执行回调
     * @return 退出码@exitCode
     */
    int execute(List<String> args, OnExecutionCallback callback);
}
