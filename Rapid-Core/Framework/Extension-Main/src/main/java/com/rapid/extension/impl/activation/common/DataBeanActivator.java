package com.rapid.extension.impl.activation.common;

import com.rapid.api.Platform;
import com.rapid.framework.data.Key;
import com.rapid.framework.extension.assembly.Assembly;
import com.rapid.framework.extension.point.BaseModelActivator;
import com.rapid.framework.program.jvm.PluginWrapper;
import com.rapid.util.TypeUtils;

import java.lang.reflect.Field;
import java.util.Map;

public class DataBeanActivator extends BaseModelActivator<DataBeanConfigModel> {
    @Override
    public void activate(PluginWrapper<?, ?> wrapper, DataBeanConfigModel data) throws Exception {
        assertConfigNotNull(data.className, "class");
        ClassLoader classLoader = wrapper.getDescriptor().getClassLoader();
        Object object = Assembly.newObject(classLoader, data.className);
        assertInstanceNotNull(object, data.className);
        Key<?> key;
        if (data.name == null) {
            key = new Key<>(object.getClass());
        } else {
            key = new Key<>(object.getClass(), data.name);
        }
        Platform.getFramework().putData(key, TypeUtils.cast(object));
        if (data.attributes != null) {
            Map<String, Object> attributes = data.attributes;
            Class<?> objectClass = object.getClass();
            for (Field field : objectClass.getDeclaredFields()) {
                String fieldName = field.getName();
                Object value = attributes.get(fieldName);
                if (value != null) {
                    field.setAccessible(true);
                    field.set(object, value);
                }
            }
        }
    }
}
