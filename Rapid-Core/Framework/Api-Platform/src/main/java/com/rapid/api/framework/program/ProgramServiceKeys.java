package com.rapid.api.framework.program;

import com.rapid.api.framework.program.form.PluginPageService;
import com.rapid.api.framework.program.builtin.ProgramService;
import com.rapid.framework.data.Key;

public interface ProgramServiceKeys {
    /**
     * 微程序功能提供器
     */
    Key<ProgramService> PROGRAM = new Key<>(ProgramService.class);

    /**
     * 插件窗口提供器
     */
    Key<PluginPageService> PLUGIN_PAGE = new Key<>(PluginPageService.class);
}
