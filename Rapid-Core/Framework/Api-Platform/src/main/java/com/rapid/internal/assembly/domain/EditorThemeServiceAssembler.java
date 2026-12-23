package com.rapid.internal.assembly.domain;

import com.rapid.api.framework.domain.DomainServiceKeys;
import com.rapid.api.framework.domain.editor.EditorThemeService;
import com.rapid.framework.data.Key;
import com.rapid.internal.assembly.GlobalServiceAssembler;

public class EditorThemeServiceAssembler extends GlobalServiceAssembler<EditorThemeService> {

    @Override
    public Key<EditorThemeService> getKey() {
        return DomainServiceKeys.EDITOR_THEME;
    }
}
