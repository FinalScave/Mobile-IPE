package com.rapid.api.component.net;

import androidx.collection.ArrayMap;

import java.util.Map;

public class StringMapHeaders implements Headers {
    private Map<String, String> map = new ArrayMap<>();
    {
        put("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8");
        put("Accept-Encoding", "gzip, deflate");
        put("Connection", "keep-alive");
    }

    @Override
    public Map<String, String> getHeaderMap() {
        return map;
    }

    @Override
    public String getValue(String key) {
        return map.get(key);
    }

    public void put(String key, String value) {
        map.put(key, value);
    }

    public void putAll(Map<String, String> target) {
        map.putAll(target);
    }
}
