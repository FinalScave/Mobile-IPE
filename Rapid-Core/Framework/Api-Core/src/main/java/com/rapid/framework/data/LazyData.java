package com.rapid.framework.data;

import com.rapid.util.function.Supplier;

public abstract class LazyData<T> {
    public static <V> LazyData<V> create(Supplier<V> supplier) {
        return new LazyData<V>() {
            @Override
            protected V initialize() {
                return supplier.get();
            }
        };
    }

    private volatile T value;

    public T getValue() {
        if (value == null) {
            value = initialize();
        }
        return value;
    }

    protected abstract T initialize();
}
