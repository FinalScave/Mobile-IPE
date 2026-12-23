package com.rapid.api.framework.domain;

import com.rapid.api.framework.domain.window.WindowEvent;
import com.rapid.framework.data.Key;

/**
 * 代码相关事件键名定义
 */
public interface DomainEventKeys {
    /**
     * 编辑窗口事件
     */
    Key<WindowEvent> WINDOW = new Key<>(WindowEvent.class);
}
