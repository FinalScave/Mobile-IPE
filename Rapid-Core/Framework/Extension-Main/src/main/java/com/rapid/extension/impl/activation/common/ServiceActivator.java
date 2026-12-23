package com.rapid.extension.impl.activation.common;

import com.rapid.api.Platform;
import com.rapid.framework.data.Key;
import com.rapid.framework.extension.ActivateException;
import com.rapid.framework.extension.assembly.Assembly;
import com.rapid.framework.extension.point.BaseJSONActivator;
import com.rapid.framework.program.jvm.PluginWrapper;
import com.rapid.util.TypeUtils;

import org.json.JSONObject;

import java.lang.reflect.Field;

/**
 * Service扩展点激活器
 */
public class ServiceActivator extends BaseJSONActivator {
    @Override
    public void activate(PluginWrapper<?, ?> wrapper, JSONObject data) throws Exception {
        String interfaceClassName = data.optString("class", null);
        assertConfigNotNull(interfaceClassName, "class");
        String implClassName = data.optString("implClass", null);
        assertConfigNotNull(implClassName, "implClass");

        ClassLoader classLoader = wrapper.getDescriptor().getClassLoader();
        Class<?> interfaceClass = classLoader.loadClass(interfaceClassName);
        Key<?> key;
        try {
            Field keyField = interfaceClass.getDeclaredField("KEY");
            key = (Key<?>) keyField.get(null);
        } catch (NoSuchFieldException ignore) {
            key = new Key<>(interfaceClass);
        }
        Object serviceImpl = Assembly.createInstance(classLoader, implClassName);
        Platform.getFramework().putData(TypeUtils.cast(key), TypeUtils.cast(serviceImpl));
    }
}
