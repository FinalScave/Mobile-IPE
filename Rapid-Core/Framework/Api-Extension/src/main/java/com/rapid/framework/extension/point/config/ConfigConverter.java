package com.rapid.framework.extension.point.config;

import org.json.JSONObject;

/**
 * 扩展点数据转换器
 */
public interface ConfigConverter<T> {
    /**
     * 转换扩展点数据
     * @param activatorClass 激活器类型
     * @param source JSON数据
     * @return 转换后的扩展点数据
     */
    T convert(Class<?> activatorClass, JSONObject source);
}
