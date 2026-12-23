package com.rapid.framework;

import com.rapid.framework.data.Key;
import com.rapid.framework.event.DefaultEventManager;
import com.rapid.framework.event.Event;
import com.rapid.framework.event.EventManager;
import com.rapid.util.function.Predicate;

/**
 * 基础操作单元实现类
 */
public abstract class BaseEventFramework implements EventFramework {
    protected final EventManager eventManager;

    public BaseEventFramework() {
        this.eventManager = new DefaultEventManager();
    }

    @Override
    public <E extends Event> void addEvent(Key<E> key, E event) {
        eventManager.addEvent(key, event);
    }

    @Override
    public <E extends Event> void removeEvent(Key<E> key, E event) {
        eventManager.removeEvent(key, event);
    }

    @Override
    public <E extends Event> void dispatchEvent(Key<E> key, EventManager.EventDispatcher<E> dispatcher) {
        eventManager.dispatchEvent(key, dispatcher);
    }

    @Override
    public void removeEventIf(Predicate<Event> predicate) {
        eventManager.removeEventIf(predicate);
    }

    @Override
    public void dispose() {
        eventManager.dispose();
    }
}
