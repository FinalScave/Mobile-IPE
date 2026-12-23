package com.rapid.framework.extension.point.config;

import com.rapid.framework.extension.point.ModelActivator;
import com.rapid.util.thirdparty.json.JSONUtils;

import org.json.JSONObject;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;

public class ModelConfigConverter implements ConfigConverter<Object> {
    @Override
    public Object convert(Class<?> activatorClass, JSONObject source) {
        Class<?> clazz = activatorClass;
        while (clazz != null) {
            Type genericSuperclass = clazz.getGenericSuperclass();
            if (genericSuperclass instanceof ParameterizedType) {
                ParameterizedType parameterizedType = ((ParameterizedType) genericSuperclass);
                Type type = parameterizedType.getActualTypeArguments()[0];
                return JSONUtils.parseObject(source, type);
            }
            for (Type genericInterface : clazz.getGenericInterfaces()) {
                if (genericInterface instanceof ParameterizedType) {
                    ParameterizedType parameterizedType = ((ParameterizedType) genericInterface);
                    Type rawType = parameterizedType.getRawType();
                    Class<?> rawClass = (Class<?>) rawType;
                    if (!ModelActivator.class.isAssignableFrom(rawClass)) {
                        continue;
                    }
                    Type type = parameterizedType.getActualTypeArguments()[0];
                    return JSONUtils.parseObject(source, type);
                }
            }
            clazz = clazz.getSuperclass();
        }
        return null;
    }
}
