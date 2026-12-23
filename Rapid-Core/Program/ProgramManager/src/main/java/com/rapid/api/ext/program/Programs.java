package com.rapid.api.ext.program;

import com.rapid.api.Platform;
import com.rapid.framework.program.Program;
import com.rapid.program.impl.manager.ProgramManagerImpl;

/**
 * 微程序环境工具类
 */
public class Programs {

    /**
     * 判断是否有指定微程序
     * @param id 微程序ID
     */
    public static boolean hasProgram(String id) {
        return ProgramManagerImpl.getInstance().hasProgram(id);
    }

    /**
     * 查找指定ID的微程序组件
     * @param id 微程序ID
     */
    public static Program<?> findProgram(String id) {
        return ProgramManagerImpl.getInstance().findProgram(id);
    }
}
