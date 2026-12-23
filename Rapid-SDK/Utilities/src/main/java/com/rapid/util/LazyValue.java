package com.rapid.util;

import com.rapid.util.function.Supplier;

public abstract class LazyValue<T> {
    public static <T> LazyValue<T> create(Supplier<T> supplier) {
        return new LazyValue<T>() {
            @Override
            public T assemble() {
                return supplier.get();
            }
        };
    }
    private volatile T value;

    public synchronized T getValue() {
        if (value == null) {
            value = assemble();
        }
        return value;
    }

    protected abstract T assemble();
}
