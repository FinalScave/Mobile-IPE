package com.rapid.api.component.net;

public interface BodyAdapter<T> {
    T adapt(Body body);
}