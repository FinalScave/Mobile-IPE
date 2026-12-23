package com.rapid.program.impl.manager;

import com.rapid.framework.program.ProgramEngine;
import com.rapid.framework.program.agent.ProgramAgent;
import com.rapid.framework.program.agent.ProgramAgentCenter;
import com.rapid.program.impl.android.activation.PluginAgent;
import com.rapid.program.impl.js.JSProgramAgent;

/**
 * 微程序激活器注册表实现
 * 由于微程序引擎种类极其有限，故此类不再使用Map作为注册表
 */
public class ProgramAgentCenterImpl implements ProgramAgentCenter {
    @Override
    public ProgramAgent<?, ?, ?> withEngine(ProgramEngine engine) {
        switch (engine) {
            case PLUGIN:
                return new PluginAgent();
            case JS:
                return new JSProgramAgent();
        }
        return null;
    }
}
