package com.rapid.extension.impl.activation.domain;

import com.rapid.api.framework.domain.DomainServiceKeys;
import com.rapid.api.framework.domain.editor.EditorMenuAction;
import com.rapid.api.framework.domain.editor.EditorTextMenuService;
import com.rapid.extension.impl.activation.MenuActivator;
import com.rapid.framework.data.Key;

/**
 * 编辑器代码菜单启动器
 */
public class EditorTextMenuActivator
        extends MenuActivator<EditorMenuAction, EditorTextMenuService> {

    @Override
    public Key<EditorTextMenuService> getKey() {
        return DomainServiceKeys.EDITOR_TEXT_MENU;
    }
}
