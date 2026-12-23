package com.qiplat.develop.framework.domain.editor

import com.rapid.api.ext.framework.ReducibleMenuService
import com.rapid.api.framework.domain.editor.EditorCodeMenuService
import com.rapid.api.framework.domain.editor.EditorMenuAction

class EditorCodeMenuServiceImpl: ReducibleMenuService<EditorMenuAction>(), EditorCodeMenuService {

    init {
        registerMenuAction(GotoDefinitionsMenuAction())
        registerMenuAction(GotoImplementationsMenuAction())
        registerMenuAction(FindReferencesMenuAction())
        registerMenuAction(FindSymbolsMenuAction())
        registerMenuAction(RenameSymbolMenuAction())
        registerMenuAction(CodeRefactorMenuAction())
        registerMenuAction(CodeGenerateMenuAction())
    }
}