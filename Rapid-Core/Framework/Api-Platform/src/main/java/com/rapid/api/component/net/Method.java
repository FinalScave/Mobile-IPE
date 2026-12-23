package com.rapid.api.component.net;

public enum Method {
    GET("GET"),
    POST("POST"),
    PUT("PUT"),
    DELETE("DELETE");
    private final String name;

    Method(String name) {
        this.name = name;
    }
}