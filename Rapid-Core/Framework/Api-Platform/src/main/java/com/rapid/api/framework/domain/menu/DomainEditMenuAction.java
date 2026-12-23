package com.rapid.api.framework.domain.menu;

import com.rapid.api.component.widget.window.Window;
import com.rapid.framework.action.menu.MenuAction;

public interface DomainEditMenuAction extends MenuAction<Window> {
    String ID_EDIT_UNDO = "ID_EDIT_UNDO";
    String ID_EDIT_REDO = "ID_EDIT_REDO";
    String ID_EDIT_PASTE = "ID_EDIT_PASTE";
    String ID_EDIT_FIND = "ID_EDIT_FIND";
    String ID_EDIT_REPLACE = "ID_EDIT_REPLACE";
    String ID_EDIT_GOTO = "ID_EDIT_GOTO";
    String ID_EDIT_COPY = "ID_EDIT_COPY";
    String ID_EDIT_DELETE = "ID_EDIT_DELETE";
    String ID_EDIT_FORMAT = "ID_EDIT_FORMAT";
    @Override
    default String getParentId() {
        return ID_ROOT;
    }
}
