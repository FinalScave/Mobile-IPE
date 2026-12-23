package com.rapid.api.component.net;

public interface ResponseAdapter<T> {
    T adapt(Response response);
}