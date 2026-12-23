package com.rapid.internal.assembly.domain;

import com.rapid.api.framework.domain.DomainServiceKeys;
import com.rapid.api.framework.domain.editor.EditorCodeMenuService;
import com.rapid.framework.data.Key;
import com.rapid.internal.assembly.GlobalServiceAssembler;

public class EditorCodeMenuServiceAssembler extends GlobalServiceAssembler<EditorCodeMenuService> {
    @Override
    public Key<EditorCodeMenuService> getKey() {
        return DomainServiceKeys.EDITOR_CODE_MENU;
    }
}
