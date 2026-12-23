package com.rapid.framework.event;

import android.util.ArrayMap;

import com.rapid.framework.Asynchronous;
import com.rapid.framework.BackgroundTask;
import com.rapid.framework.data.Key;
import com.rapid.util.function.Consumer;
import com.rapid.util.function.Predicate;

import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class DefaultEventManager implements EventManager {
    private ReadWriteLock lock = new ReentrantReadWriteLock();
    private Map<Key<? extends Event>, EventRegistry<?>> eventRegistryMap = new ArrayMap<>();

    @Override
    public void dispose() {
        eventRegistryMap.clear();
        eventRegistryMap = null;
    }

    @Override
    public <E extends Event> void addEvent(Key<E> key, E event) {
        EventRegistry<E> registry = getEventRegistry(key);
        lock.writeLock().lock();
        registry.add(event);
        lock.writeLock().unlock();
    }

    @Override
    public <E extends Event> void removeEvent(Key<E> key, E event) {
        EventRegistry<E> registry = getEventRegistry(key);
        lock.writeLock().lock();
        registry.remove(event);
        lock.writeLock().unlock();
    }

    @Override
    public <E extends Event> void dispatchEvent(Key<E> key, EventDispatcher<E> dispatcher) {
        EventRegistry<E> registry = getEventRegistry(key);
        lock.readLock().lock();
        try {
            registry.forEach(event -> {
                if (event instanceof Asynchronous) {
                    BackgroundTask.getInstance().execute(() -> dispatcher.dispatch(event));
                } else {
                    dispatcher.dispatch(event);
                }
            });
        } catch (Throwable e) {
            e.printStackTrace();
        } finally {
            lock.readLock().unlock();
        }
    }

    @Override
    public void removeEventIf(Predicate<Event> predicate) {
        for (Map.Entry<Key<? extends Event>, EventRegistry<?>> entry : eventRegistryMap.entrySet()) {
            List<?> events = entry.getValue().getAll();
            Iterator<?> eventIt = events.iterator();
            while (eventIt.hasNext()) {
                if (predicate.test((Event) eventIt.next())) {
                    eventIt.remove();
                }
            }
        }
    }

    @SuppressWarnings("unchecked")
    private <E extends Event> EventRegistry<E> getEventRegistry(Key<E> key) {
        EventRegistry<E> registry = (EventRegistry<E>) eventRegistryMap.get(key);
        if (registry == null) {
            registry = new DefaultEventRegistry<>();
            eventRegistryMap.put(key, registry);
        }
        return registry;
    }
}
