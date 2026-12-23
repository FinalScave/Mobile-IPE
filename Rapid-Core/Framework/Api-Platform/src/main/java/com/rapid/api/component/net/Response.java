package com.rapid.api.component.net;

public interface Response {
    int getCode();

    byte[] getBytes();

    String asString();
}