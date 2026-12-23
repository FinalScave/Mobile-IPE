package com.qiplat.develop.framework.program.menu;

import com.rapid.api.ext.framework.ReducibleMenuService;
import com.rapid.api.framework.program.menu.ProgramMenuAction;
import com.rapid.api.framework.program.menu.ProgramMenuService;
import com.rapid.framework.data.Key;

/**
 * 微程序管理菜单功能提供器
 */
public class ProgramMenuServiceImpl extends ReducibleMenuService<ProgramMenuAction>
        implements ProgramMenuService {
    public final static Key<ProgramMenuService> KEY = new Key<>(ProgramMenuService.class);

    public ProgramMenuServiceImpl() {
        registerMenuAction(new StartProgramMenuAction());
        registerMenuAction(new StopProgramMenuAction());
        registerMenuAction(new UninstallProgramMenuAction());
        //registerMenuAction(new GenerateExtensionDocumentMenuAction());
    }
}
