package com.rapid.api.framework.common.command;

public interface ArgumentsAdapter<T> {
    Arguments adapt(T source);
}
