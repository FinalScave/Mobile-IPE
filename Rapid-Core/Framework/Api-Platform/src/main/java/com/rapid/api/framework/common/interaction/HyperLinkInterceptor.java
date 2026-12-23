package com.rapid.api.framework.common.interaction;

import com.rapid.framework.data.link.HyperLink;

/**
 * 超链接拦截器接口,如果需要拦截日志中超链接点击事件,可以注册该拦截器
 */
public interface HyperLinkInterceptor {
    /**
     * 拦截指定超链接，并返回该拦截器提供的对于该超链接的打开方式
     * @param link 超链接对象
     * @return 超链接打开方式集
     */
    HyperLinkOpeningOption[] intercept(HyperLink link);
}
