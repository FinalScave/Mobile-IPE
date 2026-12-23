package com.rapid.api.project.component;

public interface StatePersistent<T> {
    T getState();

    void loadState(T state);

    PersistenceConfig getPersistenceConfig();
}
