package com.rapid.api.component.page.side;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;

import com.rapid.api.component.page.ActionablePage;
import com.rapid.api.component.page.FragmentLifecycleEvent;

/**
 * 功能页接口
 */
public interface ToolPage extends ActionablePage, FragmentLifecycleEvent {
    /**
     * 工具页的ID
     * @return 工具页的唯一ID
     */
    String getPageId();

    /**
     * 获取页面名称
     *
     * @return 页面名称
     */
    String getName();

    /**
     * 注入Context
     */
    void attachContext(Context context);

    /**
     * 创建视图
     */
    View createView(Context context, ViewGroup container);

    /**
     * 工具页的向标，决定工具页会放在哪边(左边还是右边，或者下边)
     * @return 向标
     */
    PageAnchor getAnchor();

    /**
     * 获取工具页提供的菜单
     */
    ToolPageMenuRegistry getMenus();
}
