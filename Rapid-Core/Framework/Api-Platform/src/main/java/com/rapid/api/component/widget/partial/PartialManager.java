package com.rapid.api.component.widget.partial;

import com.rapid.api.component.page.FragmentLifecycleEvent;

/**
 * 分部布局管理器
 */
public interface PartialManager extends FragmentLifecycleEvent {
    /**
     * 分部布局容器
     * @param container 容器
     * @param page 分部布局
     */
    void createPartialPage(PartialContainer container, PartialPage page);
}
