package com.rapid.api.component.designer.property;

public class ObjectValue<T> implements Value<T> {
    protected Property property;
    protected T value;

    public ObjectValue(Property property) {
        this.property = property;
    }

    public ObjectValue(Property property, T value) {
        this.property = property;
        this.value = value;
    }

    @Override
    public Property getProperty() {
        return property;
    }

    @Override
    public T get() {
        return value;
    }

    @Override
    public void set(T t) {
        this.value = t;
    }

    @Override
    public boolean isNull() {
        return value == null;
    }
}
