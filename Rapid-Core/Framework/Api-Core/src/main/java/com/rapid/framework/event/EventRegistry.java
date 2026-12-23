package com.rapid.framework.event;

import com.rapid.framework.data.registry.ListRegistry;

/**
 * 事件注册表
 */
public interface EventRegistry<E extends Event> extends ListRegistry<E> {
}
