package com.rapid.api.framework.program.menu;

import com.rapid.framework.action.menu.MenuAction;
import com.rapid.framework.program.wrapper.ProgramWrapper;

/**
 * 微程序管理菜单动作接口
 */
public interface ProgramMenuAction extends MenuAction<ProgramWrapper<?,?,?>> {
    String ID_SETTING = "setting";
    String ID_START = "start";
    String ID_STOP = "stop";
    String ID_UNINSTALL = "uninstall";
}
