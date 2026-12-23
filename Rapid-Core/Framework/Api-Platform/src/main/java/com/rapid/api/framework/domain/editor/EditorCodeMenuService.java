package com.rapid.api.framework.domain.editor;

import com.rapid.internal.extension.ExtensionPoints;
import com.rapid.framework.extension.annotation.AssembleBy;
import com.rapid.framework.extension.annotation.ExtendBy;
import com.rapid.framework.service.menu.MenuService;
import com.rapid.internal.assembly.domain.EditorCodeMenuServiceAssembler;

/**
 * 编辑器代码操作菜单提供器
 */
@ExtendBy(ExtensionPoints.EDITOR_MENU_CODE)
@AssembleBy(EditorCodeMenuServiceAssembler.class)
public interface EditorCodeMenuService extends MenuService<EditorMenuAction> {
}
