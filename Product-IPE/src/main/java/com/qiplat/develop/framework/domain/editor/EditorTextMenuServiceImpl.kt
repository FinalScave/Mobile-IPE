package com.qiplat.develop.framework.domain.editor

import com.rapid.api.ext.framework.ReducibleMenuService
import com.rapid.api.framework.domain.editor.EditorMenuAction
import com.rapid.api.framework.domain.editor.EditorTextMenuService

class EditorTextMenuServiceImpl: ReducibleMenuService<EditorMenuAction>(), EditorTextMenuService {

    init {
        registerMenuAction(SelectAllMenuAction())
        registerMenuAction(CutTextMenuAction())
        registerMenuAction(CopyTextMenuAction())
        registerMenuAction(PasteTextMenuAction())
    }

}