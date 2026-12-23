package com.rapid.framework.data;

import java.util.Objects;

public final class Key<T> {
    public Class<T> interfaceClass;
    public String identifier;

    public Key(Class<T> interfaceClass) {
        this.interfaceClass = interfaceClass;
    }

    public Key(Class<T> interfaceClass, String identifier) {
        this.interfaceClass = interfaceClass;
        this.identifier = identifier;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Key<?> key = (Key<?>) o;
        return Objects.equals(interfaceClass, key.interfaceClass) && Objects.equals(identifier, key.identifier);
    }

    @Override
    public int hashCode() {
        return Objects.hash(interfaceClass, identifier);
    }

    public static Key<?> ofClass(String className) throws ClassNotFoundException {
        return new Key<>(Class.forName(className));
    }

    public static Key<?> ofClass(ClassLoader classLoader, String className) throws ClassNotFoundException {
        return new Key<>(classLoader.loadClass(className));
    }
}
