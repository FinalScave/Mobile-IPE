package com.rapid.api.component.page.side;

import com.rapid.api.component.page.ActionablePage;

/**
 * 侧边功能页面接口
 * @author Scave
 */
public interface SidePage extends ActionablePage {

    /**
     * 向侧边布局添加新页面
     * @param page 欲添加的Fragment
     */
    void addPage(ToolPage page);

    /**
     * 查找指定标题的功能页
     * @param pageId 工具页ID
     */
    ToolPage findPage(String pageId);

    /**
     * 查找指定类型的工具页
     */
    <T extends ToolPage> T findPage(Class<T> pageClass);

    /**
     * 移除指定页面
     * @param pageId 工具页ID
     */
    void removePage(String pageId);

    /**
     * 获取向标
     */
    PageAnchor getAnchor();
}
