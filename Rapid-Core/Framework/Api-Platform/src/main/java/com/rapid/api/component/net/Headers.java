package com.rapid.api.component.net;

import java.util.Map;

public interface Headers {
    Map<String, String> getHeaderMap();

    String getValue(String key);
}