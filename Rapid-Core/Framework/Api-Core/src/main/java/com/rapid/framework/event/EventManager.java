package com.rapid.framework.event;

import com.rapid.framework.Disposable;
import com.rapid.framework.data.Key;
import com.rapid.util.function.Predicate;

public interface EventManager extends Disposable {
    /**
     * 注册事件
     * @param key 键
     * @param event 事件处理器
     */
    <E extends Event> void addEvent(Key<E> key, E event);

    /**
     * 移除事件
     * @param key 事件的键
     */
    <E extends Event> void removeEvent(Key<E> key, E event);

    /**
     * 分发事件
     * @param key 事件的键名
     * @param dispatcher 事件处理器
     */
    <E extends Event> void dispatchEvent(Key<E> key, EventDispatcher<E> dispatcher);

    /**
     * 移除满足条件的事件
     * @param predicate 条件
     */
    void removeEventIf(Predicate<Event> predicate);

    /**
     * 事件处理器
     * @param <E> 事件类型
     */
    interface EventDispatcher<E extends Event> {
        /**
         * 触发事件
         * @param event 事件
         */
        void dispatch(E event);
    }
}
