package com.qiplat.develop.framework.project.file

import com.rapid.api.ext.framework.ReducibleMenuService
import com.rapid.api.framework.project.file.FileMenuAction
import com.rapid.api.framework.project.file.FileMenuService

class FileMenuServiceImpl: ReducibleMenuService<FileMenuAction>(), FileMenuService {

    init {
        registerMenuAction(CopyFileMenuAction())
        registerMenuAction(PasteFileMenuAction())
        registerMenuAction(RefreshDirMenuAction())
        registerMenuAction(CreateDirMenuAction())
        registerMenuAction(DeleteFileMenuAction())
        registerMenuAction(RenameFileMenuAction())
        registerMenuAction(ImportFileMenuAction())
        registerMenuAction(ImportPictureMenuAction())
        registerMenuAction(CreateFileMenuAction())
        registerMenuAction(OpenFileMenuAction())
    }
}