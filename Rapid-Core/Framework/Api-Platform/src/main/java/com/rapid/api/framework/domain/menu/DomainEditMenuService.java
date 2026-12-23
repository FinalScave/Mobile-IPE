package com.rapid.api.framework.domain.menu;

import com.rapid.framework.extension.annotation.AssembleBy;
import com.rapid.framework.extension.annotation.ExtendBy;
import com.rapid.framework.service.menu.MenuService;
import com.rapid.internal.assembly.domain.DomainMenuServiceAssembler;
import com.rapid.internal.extension.ExtensionPoints;

/**
 * 代码界面菜单功能提供器
 * @author Scave
 */
@ExtendBy(ExtensionPoints.DOMAIN_MENU_EDIT)
@AssembleBy(DomainMenuServiceAssembler.class)
public interface DomainEditMenuService extends MenuService<DomainEditMenuAction> {
}
