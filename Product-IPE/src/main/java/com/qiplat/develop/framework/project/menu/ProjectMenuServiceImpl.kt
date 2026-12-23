package com.qiplat.develop.framework.project.menu

import com.rapid.api.ext.framework.ReducibleMenuService
import com.rapid.api.framework.project.menu.ProjectMenuAction
import com.rapid.api.framework.project.menu.ProjectMenuService

class ProjectMenuServiceImpl : ReducibleMenuService<ProjectMenuAction>(), ProjectMenuService {

    init {
        registerMenuAction(BackupProjectMenuAction())
        registerMenuAction(ShareProjectMenuAction())
        registerMenuAction(DeleteProjectMenuAction())
        registerMenuAction(RenameProjectMenuAction())
    }
}