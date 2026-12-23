package com.rapid.api.framework.program;

import com.rapid.api.framework.program.builtin.LoadBuiltinProgramAction;
import com.rapid.api.framework.program.form.StartPluginPageAction;
import com.rapid.api.framework.program.form.StartPluginPageAction2;
import com.rapid.api.framework.program.form.StartPluginPageAction3;
import com.rapid.api.framework.program.form.StartPluginPageAction4;
import com.rapid.framework.data.Key;

public interface ProgramActionKeys {

    /**
     * 加载内置微程序组件
     */
    Key<LoadBuiltinProgramAction> LOAD_BUILTIN_PROGRAM = new Key<>(LoadBuiltinProgramAction.class);

    /**
     * 切换插件窗口
     */
    Key<StartPluginPageAction> START_PLUGIN_PAGE = new Key<>(StartPluginPageAction.class);

    /**
     * 切换插件窗口
     */
    Key<StartPluginPageAction2> START_PLUGIN_PAGE2 = new Key<>(StartPluginPageAction2.class);

    /**
     * 切换插件窗口
     */
    Key<StartPluginPageAction3> START_PLUGIN_PAGE3 = new Key<>(StartPluginPageAction3.class);

    /**
     * 切换插件窗口
     */
    Key<StartPluginPageAction4> START_PLUGIN_PAGE4 = new Key<>(StartPluginPageAction4.class);
}
