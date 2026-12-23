package com.rapid.extension.impl.activation.domain;

import com.rapid.api.framework.domain.DomainServiceKeys;
import com.rapid.api.framework.domain.editor.EditorCodeMenuService;
import com.rapid.api.framework.domain.editor.EditorMenuAction;
import com.rapid.extension.impl.activation.MenuActivator;
import com.rapid.framework.data.Key;

/**
 * 编辑器代码菜单启动器
 */
public class EditorCodeMenuActivator
        extends MenuActivator<EditorMenuAction, EditorCodeMenuService> {

    @Override
    public Key<EditorCodeMenuService> getKey() {
        return DomainServiceKeys.EDITOR_CODE_MENU;
    }
}
