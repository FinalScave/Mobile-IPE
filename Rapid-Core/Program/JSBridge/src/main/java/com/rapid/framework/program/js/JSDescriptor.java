package com.rapid.framework.program.js;

import com.rapid.framework.program.ProgramDescriptor;

/**
 * Created by Scave on 2024/10/23
 */
public interface JSDescriptor extends ProgramDescriptor {
    /**
     * 获取JS微组件运行时
     */
    JSRuntime getRuntime();
}
