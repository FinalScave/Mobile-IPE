package com.qiplat.develop.framework.domain.window

import com.rapid.api.ext.framework.ReducibleMenuService
import com.rapid.api.framework.domain.window.TabMenuAction
import com.rapid.api.framework.domain.window.TabMenuService

class TabMenuServiceImpl : ReducibleMenuService<TabMenuAction?>(), TabMenuService {

    init {
        registerMenuAction(CloseCurrentTabMenuAction())
        registerMenuAction(CloseOthersTabMenuAction())
        registerMenuAction(CloseAllTabMenuAction())
    }
}
