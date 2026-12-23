package com.rapid.api.framework.project.file;

import com.rapid.internal.extension.ExtensionPoints;
import com.rapid.framework.extension.annotation.ExtendBy;
import com.rapid.framework.service.menu.MenuService;
import com.rapid.framework.extension.annotation.AssembleBy;
import com.rapid.internal.assembly.project.FileMenuProviderAssembler;

/**
 * 项目菜单提供器
 * @author Scave
 */
@ExtendBy(ExtensionPoints.FILE_MENU)
@AssembleBy(FileMenuProviderAssembler.class)
public interface FileMenuService extends MenuService<FileMenuAction> {
}
