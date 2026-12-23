package com.rapid.api.framework.domain.window;

import com.rapid.internal.extension.ExtensionPoints;
import com.rapid.framework.extension.annotation.AssembleBy;
import com.rapid.internal.assembly.domain.TabMenuServiceAssembler;
import com.rapid.framework.extension.annotation.ExtendBy;
import com.rapid.framework.service.menu.MenuService;

/**
 * 多窗口Tab栏菜单功能提供器
 * @author Scave
 */
@ExtendBy(ExtensionPoints.DOMAIN_MENU_TAB)
@AssembleBy(TabMenuServiceAssembler.class)
public interface TabMenuService extends MenuService<TabMenuAction> {
}
