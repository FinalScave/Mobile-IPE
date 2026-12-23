package com.qiplat.develop.framework.program;

import com.qiplat.develop.App;
import com.qiplat.develop.framework.program.form.PluginPageServiceImpl;
import com.qiplat.develop.framework.program.inner.ProgramServiceImpl;
import com.qiplat.develop.framework.program.menu.ProgramMenuServiceImpl;
import com.rapid.api.Unit;
import com.rapid.api.framework.program.ProgramFramework;
import com.rapid.api.framework.program.ProgramServiceKeys;
import com.rapid.framework.Rapid;

/**
 * 通常框架类
 */
public final class ProgramFrameworkImpl implements ProgramFramework {

    public ProgramFrameworkImpl() {
        initialize();
    }

    @Override
    public void dispose() {

    }

    @Override
    public String getIdentifier() {
        return Unit.PROGRAM.name;
    }

    public void initialize() {
        Rapid framework = App.CORE;
        //加载插件功能
        framework.registerService(ProgramServiceKeys.PROGRAM, new ProgramServiceImpl());

        //插件窗口提供器
        framework.registerService(ProgramServiceKeys.PLUGIN_PAGE, new PluginPageServiceImpl());

        //插件菜单
        framework.registerService(ProgramMenuServiceImpl.KEY, new ProgramMenuServiceImpl());
    }
}
