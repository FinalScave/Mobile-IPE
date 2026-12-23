package com.rapid.api.ext.framework;

import com.rapid.framework.data.registry.DefaultListRegistry;
import com.rapid.framework.extension.Reducible;

public class ReducibleListRegistry<T> extends DefaultListRegistry<T> implements Reducible {
    @Override
    public void reduceBy(ClassLoader classLoader) {
        removeIf(t -> t.getClass().getClassLoader() == classLoader);
    }
}
