package com.rapid.api.framework.common.interaction;

import com.rapid.internal.extension.ExtensionPoints;
import com.rapid.framework.extension.annotation.AssembleBy;
import com.rapid.framework.data.link.HyperLink;
import com.rapid.framework.data.registry.ListRegistry;
import com.rapid.internal.assembly.domain.HyperLinkServiceAssembler;
import com.rapid.framework.extension.annotation.ExtendBy;
import com.rapid.framework.service.Service;

import java.util.List;

@ExtendBy(ExtensionPoints.HYPERLINK_INTERCEPTOR)
@AssembleBy(HyperLinkServiceAssembler.class)
public interface HyperLinkService extends Service, ListRegistry<HyperLinkInterceptor> {
    /**
     * 获取指定超链接的打开方式
     * @param link 打开方式
     * @return 超链接打开选项
     */
    List<HyperLinkOpeningOption> getOpeningOptions(HyperLink link);
}
