package com.rapid.framework.service;

import android.util.ArrayMap;

import com.rapid.util.function.Consumer;

import java.util.Map;

public class DefaultServiceIntegrator implements ServiceIntegrator {
    protected Map<Class<? extends Service>, Service> serviceMap = new ArrayMap<>();

    @Override
    public void dispose() {
        serviceMap.clear();
        serviceMap = null;
    }

    @Override
    public synchronized <T extends Service> void addService(Class<T> klass, T service) {
        serviceMap.put(klass, service);
    }

    @Override
    public <T extends Service> boolean hasService(Class<T> klass) {
        return getService(klass) != null;
    }

    @SuppressWarnings("unchecked")
    @Override
    public synchronized <T extends Service> T getService(Class<T> klass) {
        return (T) serviceMap.get(klass);
    }

    @Override
    public <T extends Service> void withService(Class<T> klass, Consumer<T> consumer) {
        T service = getService(klass);
        if (service != null) {
            consumer.accept(service);
        }
    }
}