package com.rapid.framework.data.registry;

import com.rapid.util.function.Predicate;

import java.util.ArrayList;
import java.util.List;

public class DefaultObservableListRegistry<T> extends DefaultListRegistry<T> implements ObservableListRegistry<T> {
    protected List<RegistryObserver<T>> observers = new ArrayList<>();

    @Override
    public void add(T item) {
        super.add(item);
        notifyOnAdd(item);
    }

    @Override
    public boolean remove(T element) {
        boolean result = super.remove(element);
        notifyOnRemove(element);
        return result;
    }

    @Override
    public List<T> removeIf(Predicate<T> predicate) {
        List<T> removed = super.removeIf(predicate);
        for (T t : removed) {
            notifyOnRemove(t);
        }
        return removed;
    }

    @Override
    public boolean replace(int index, T newElement) {
        T t = list.get(index);
        boolean r = super.replace(index, newElement);
        notifyOnReplace(t, newElement);
        return r;
    }

    @Override
    public boolean replace(T originElement, T newElement) {
        boolean r = super.replace(originElement, newElement);
        notifyOnReplace(originElement, newElement);
        return r;
    }

    @Override
    public void addObserver(RegistryObserver<T> observer) {
        observers.add(observer);
    }

    @Override
    public void removeObserver(RegistryObserver<T> observer) {
        observers.remove(observer);
    }

    private void notifyOnAdd(T element) {
        for (RegistryObserver<T> observer : observers) {
            observer.onAdd(element);
        }
    }

    private void notifyOnRemove(T element) {
        for (RegistryObserver<T> observer : observers) {
            observer.onRemove(element);
        }
    }

    private void notifyOnReplace(T oldElement, T newElement) {
        for (RegistryObserver<T> observer : observers) {
            observer.onReplace(oldElement, newElement);
        }
    }
}
