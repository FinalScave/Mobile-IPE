package com.rapid.framework.data.variant;

public final class ObjectVariant<T> {
    private T value;

    public ObjectVariant() {
    }

    public ObjectVariant(T value) {
        this.value = value;
    }

    public T getValue() {
        return value;
    }

    public void setValue(T value) {
        this.value = value;
    }

    public static <T> ObjectVariant<T> of(T value) {
        return new ObjectVariant<>(value);
    }
}
