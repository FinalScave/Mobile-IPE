package com.rapid.framework.data.registry;

/**
 * 可观察的列表注册表
 */
public interface ObservableListRegistry<T> extends ListRegistry<T> {
    void addObserver(RegistryObserver<T> observer);

    void removeObserver(RegistryObserver<T> observer);
}
