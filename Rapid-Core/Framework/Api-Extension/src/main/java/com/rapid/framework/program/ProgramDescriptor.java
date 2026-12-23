package com.rapid.framework.program;

import java.io.File;

/**
 * 微程序描述信息接口
 */
public interface ProgramDescriptor {
    /**
     * 获取微程序运行目录
     */
    File getProgramDir();
}
