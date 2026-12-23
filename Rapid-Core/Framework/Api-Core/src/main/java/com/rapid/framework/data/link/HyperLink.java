package com.rapid.framework.data.link;

import java.net.URI;

/**
 * 超链接模型接口
 */
public interface HyperLink {
    /**
     * 获取超链接名称
     */
    String getName();

    /**
     * 将超链接转换为URI
     * @return URI对象
     */
    URI asURI();
}
