package com.rapid.api.framework.domain.menu;

import com.rapid.internal.extension.ExtensionPoints;
import com.rapid.framework.extension.annotation.AssembleBy;
import com.rapid.framework.extension.annotation.ExtendBy;
import com.rapid.framework.service.menu.MenuService;
import com.rapid.internal.assembly.domain.DomainMenuServiceAssembler;

/**
 * 代码界面菜单功能提供器
 * @author Scave
 */
@ExtendBy(ExtensionPoints.DOMAIN_MENU)
@AssembleBy(DomainMenuServiceAssembler.class)
public interface DomainMenuService extends MenuService<DomainMenuAction> {
}
