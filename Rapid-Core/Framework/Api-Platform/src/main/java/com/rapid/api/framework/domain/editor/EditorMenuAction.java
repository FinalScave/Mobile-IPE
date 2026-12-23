package com.rapid.api.framework.domain.editor;

import com.rapid.api.component.widget.editor.Editor;
import com.rapid.framework.action.menu.MenuAction;

public interface EditorMenuAction extends MenuAction<Editor> {
    String ID_RENAME = "rename";
    String ID_GOTO_DEFINITIONS = "gotoDefinitions";
    String ID_GOTO_IMPLEMENTATIONS = "gotoImplementations";
    String ID_FIND_REFERENCES = "findReferences";
    String ID_SOURCE_ACTION = "sourceAction";
    String ID_CODE_REFACTOR = "refactor";
    String ID_SYMBOL = "findSymbol";
    String ID_SELECT_ALL = "selectAll";
    String ID_CUT = "cut";
    String ID_COPY = "copy";
    String ID_PASTE = "paste";

    /**
     * 在点击之后是否隐藏
     */
    default boolean dismissAfterPerform() {
        return true;
    }
}
