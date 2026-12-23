package com.rapid.api.framework.domain.editor;

import com.rapid.api.ext.framework.BaseObject;
import com.rapid.api.component.widget.editor.Editor;
import com.rapid.framework.action.menu.MenuAnchor;

public abstract class BaseEditorMenuAction extends BaseObject implements EditorMenuAction {
    @Override
    public String getParentId() {
        return ID_ROOT;
    }

    @Override
    public boolean isEnabled(Editor editor) {
        return true;
    }

    @Override
    public MenuAnchor getAnchor() {
        return MenuAnchor.END;
    }
}
