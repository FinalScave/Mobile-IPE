package com.rapid.framework.data.registry;

public interface RegistryObserver<T> {
    void onAdd(T element);
    void onRemove(T element);
    void onReplace(T oldElement, T newElement);
}
