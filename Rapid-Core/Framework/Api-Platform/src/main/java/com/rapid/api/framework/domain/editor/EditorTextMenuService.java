package com.rapid.api.framework.domain.editor;

import com.rapid.internal.extension.ExtensionPoints;
import com.rapid.framework.extension.annotation.AssembleBy;
import com.rapid.framework.extension.annotation.ExtendBy;
import com.rapid.framework.service.menu.MenuService;
import com.rapid.internal.assembly.domain.EditorTextMenuServiceAssembler;

/**
 * 编辑器文本操作菜单提供器
 */
@ExtendBy(ExtensionPoints.EDITOR_MENU_TEXT)
@AssembleBy(EditorTextMenuServiceAssembler.class)
public interface EditorTextMenuService extends MenuService<EditorMenuAction> {

}
