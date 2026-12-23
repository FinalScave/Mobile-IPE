package com.rapid.framework.data.registry;

import com.rapid.util.function.Consumer;
import com.rapid.util.function.Predicate;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class DefaultListRegistry<T> implements ListRegistry<T> {
    protected final List<T> list = new CopyOnWriteArrayList<>();

    @Override
    public void dispose() {
        list.clear();
    }

    @Override
    public void add(T item) {
        if (list.contains(item)) {
            return;
        }
        list.add(item);
    }

    @Override
    public T get(int index) {
        return list.get(index);
    }

    @Override
    public boolean remove(T element) {
        return list.remove(element);
    }

    @Override
    public List<T> removeIf(Predicate<T> predicate) {
        List<T> removed = new ArrayList<>();
        Iterator<T> iterator = list.iterator();
        while (iterator.hasNext()) {
            T next = iterator.next();
            if (predicate.test(next)) {
                removed.add(next);
                iterator.remove();
            }
        }
        return removed;
    }

    @Override
    public T findIf(Predicate<T> predicate) {
        for (T t : list) {
            if (predicate.test(t)) {
                return t;
            }
        }
        return null;
    }

    @Override
    public boolean replace(int index, T newElement) {
        list.set(index, newElement);
        return true;
    }

    @Override
    public boolean replace(T originElement, T newElement) {
        int index = list.indexOf(originElement);
        if (index == -1) {
            return false;
        }
        list.set(index, newElement);
        return true;
    }

    @Override
    public List<T> getAll() {
        return list;
    }

    @Override
    public void forEach(Consumer<T> consumer) {
        for (T t : list) {
            consumer.accept(t);
        }
    }

    @Override
    public boolean isEmpty() {
        return list.isEmpty();
    }
}
