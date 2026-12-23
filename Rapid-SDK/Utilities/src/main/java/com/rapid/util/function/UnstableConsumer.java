package com.rapid.util.function;

public interface UnstableConsumer<T> {
    void accept(T t);

    void onError(Throwable e);
}
