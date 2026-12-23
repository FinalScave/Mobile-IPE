package com.qiplat.develop.framework.domain.menu

import com.rapid.api.ext.framework.ReducibleMenuService
import com.rapid.api.framework.domain.menu.DomainMenuAction
import com.rapid.api.framework.domain.menu.DomainMenuService

class DomainMenuServiceImpl : ReducibleMenuService<DomainMenuAction>(), DomainMenuService {

    init {
        registerMenuAction(NavigationModeMenuAction())
        registerMenuAction(SaveMenuAction())
        registerMenuAction(PlatformLogMenuAction())
        registerMenuAction(BuildLogMenuAction())

        //registerMenuAction(OpenNewProjectMenuAction())

        registerMenuAction(ProjectMenuAction())
        registerMenuAction(ProjectBackupMenuAction())
        registerMenuAction(ProjectShareMenuAction())

        registerMenuAction(ToolMenuAction())
        registerMenuAction(ToolChooseColorMenuAction())
        registerMenuAction(ToolChoosePathMenuAction())
    }
}