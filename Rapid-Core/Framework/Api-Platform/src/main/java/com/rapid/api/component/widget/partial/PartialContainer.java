package com.rapid.api.component.widget.partial;

import com.rapid.api.component.page.FragmentLifecycleEvent;

/**
 * 分部布局容器
 */
public interface PartialContainer extends FragmentLifecycleEvent {
    /**
     * 设置PartialPage对象
     */
    void setPartialPage(PartialPage page);
}
