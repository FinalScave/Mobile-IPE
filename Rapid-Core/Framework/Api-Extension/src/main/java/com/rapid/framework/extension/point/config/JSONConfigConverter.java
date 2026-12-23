package com.rapid.framework.extension.point.config;

import org.json.JSONObject;

public class JSONConfigConverter implements ConfigConverter<JSONObject> {

    @Override
    public JSONObject convert(Class<?> activatorClass, JSONObject source) {
        return source;
    }
}
