package com.qiplat.develop.framework.domain.menu

import com.rapid.api.ext.framework.ReducibleMenuService
import com.rapid.api.framework.domain.menu.DomainEditMenuAction
import com.rapid.api.framework.domain.menu.DomainEditMenuService

class DomainEditMenuServiceImpl : ReducibleMenuService<DomainEditMenuAction>(), DomainEditMenuService {

    init {
        registerMenuAction(EditRedoMenuAction())
        registerMenuAction(EditPasteMenuAction())
        registerMenuAction(EditFindMenuAction())
        registerMenuAction(EditReplaceMenuAction())
        registerMenuAction(EditGotoLineMenuAction())
        registerMenuAction(EditCopyLineMenuAction())
        registerMenuAction(EditDeleteLineMenuAction())
        registerMenuAction(EditFormatMenuAction())
    }
}