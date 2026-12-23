package com.rapid.internal.assembly.domain;

import com.rapid.api.framework.domain.DomainServiceKeys;
import com.rapid.api.framework.domain.editor.EditorTextMenuService;
import com.rapid.framework.data.Key;
import com.rapid.internal.assembly.GlobalServiceAssembler;

public class EditorTextMenuServiceAssembler extends GlobalServiceAssembler<EditorTextMenuService> {

    @Override
    public Key<EditorTextMenuService> getKey() {
        return DomainServiceKeys.EDITOR_TEXT_MENU;
    }
}
