package com.rapid.framework.program.js;

import com.rapid.framework.program.Program;

/**
 * Created by Scave on 2024/10/23
 */
public interface JSProgram extends Program<JSDescriptor> {
    /**
     * 注入JS运行时
     * @param runtime JS运行时实现
     */
    void attachJsRuntime(JSRuntime runtime);
}
