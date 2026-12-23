package com.rapid.api.component.designer.property;

public interface Value<T> {
    Property getProperty();

    T get();

    void set(T t);

    boolean isNull();
}
