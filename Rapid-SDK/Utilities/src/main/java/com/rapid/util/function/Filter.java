package com.rapid.util.function;

@FunctionalInterface
public interface Filter<T> {
    boolean accept(T source);
}
