package com.rapid.api.framework.domain.window;

import com.rapid.api.component.widget.window.Window;
import com.rapid.framework.action.menu.MenuAction;

/**
 * 多窗口Tab栏MenuAction
 */
public interface TabMenuAction extends MenuAction<Window> {
    String ID_CLOSE_CURRENT = "ID_CLOSE_CURRENT";
    String ID_CLOSE_OTHERS = "ID_CLOSE_OTHER";
    String ID_CLOSE_ALL = "ID_CLOSE_ALL";
}
