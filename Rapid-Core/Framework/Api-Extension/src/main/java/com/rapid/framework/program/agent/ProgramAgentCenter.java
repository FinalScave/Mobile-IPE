package com.rapid.framework.program.agent;

import com.rapid.framework.program.ProgramEngine;

public interface ProgramAgentCenter {
    /**
     * 获取对应引擎的微程序激活器
     * @param engine 微程序引擎
     */
    ProgramAgent<?, ?, ?> withEngine(ProgramEngine engine);
}
