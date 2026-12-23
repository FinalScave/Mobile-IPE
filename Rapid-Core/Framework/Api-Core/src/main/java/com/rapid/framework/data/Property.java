package com.rapid.framework.data;

import com.rapid.framework.data.convertion.Converter;

/**
 * Created by Scave on 2024/12/9
 */
public class Property<T> {
    private T value;

    public Property(T value) {
        this.value = value;
    }

    public T get() {
        return value;
    }

    public T getOrDefault(T defValue) {
        if (value == null) {
            return defValue;
        }
        return value;
    }

    public void set(T value) {
        this.value = value;
    }

    public <O> Property<O> map(Converter<T, O> converter) {
        return new Property<>(converter.convert(value));
    }
}
