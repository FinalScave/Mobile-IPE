package com.rapid.api.project.component;

import com.rapid.util.collection.CollectionUtils;
import com.rapid.util.function.Consumer;
import com.rapid.util.text.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class DefaultComponentIntegrator implements ComponentIntegrator {
    private final ReadWriteLock lock = new ReentrantReadWriteLock();
    private final List<Component> components = new ArrayList<>();

    @Override
    public Component getComponent(String componentName) {
        Component result = null;
        lock.readLock().lock();
        for (Component component : components) {
            if (StringUtils.isEqualIgnoreCase(componentName, component.getName())) {
                result = component;
                break;
            }
        }
        lock.readLock().unlock();
        return result;
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T extends Component> T getComponent(Class<T> componentClass) {
        Component result = null;
        lock.readLock().lock();
        for (Component component : components) {
            if (component.getClass() == componentClass) {
                result = component;
                break;
            }
        }
        lock.readLock().unlock();
        return (T) result;
    }

    @Override
    public <T extends Component> void withComponent(Class<T> componentClass, Consumer<T> consumer) {
        T component = getComponent(componentClass);
        if (component != null) {
            consumer.accept(component);
        }
    }

    @Override
    public void addComponent(Component component) {
        if (hasComponent(component.getClass())) {
            return;
        }
        lock.writeLock().lock();
        try {
            components.add(component);
        } finally {
            lock.writeLock().unlock();
        }
    }

    @Override
    public boolean hasComponent(String componentName) {
        return CollectionUtils.hasAny(components,
                component -> StringUtils.isEqualIgnoreCase(component.getName(), componentName));
    }

    @Override
    public <T extends Component> boolean hasComponent(Class<T> componentClass) {
        return CollectionUtils.hasAny(components,
                component -> component.getClass() == componentClass);
    }

    @Override
    public Iterable<Component> getComponents() {
        return components;
    }

    @Override
    public void dispose() {
        for (Component component : components) {
            component.dispose();
        }
    }
}
