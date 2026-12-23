package com.rapid.framework.service;

import android.util.ArrayMap;

import com.rapid.framework.LazyComponent;
import com.rapid.framework.data.Key;
import com.rapid.util.function.Consumer;
import com.rapid.util.function.Predicate;

import java.util.Iterator;
import java.util.Map;

public class DefaultServiceManager implements ServiceManager {
    private Map<Key<? extends Service>, Service> serviceMap = new ArrayMap<>();

    @Override
    public synchronized void dispose() {
        serviceMap.clear();
        serviceMap = null;
    }

    @Override
    public synchronized <T extends Service> void registerService(Key<T> key, T service) {
        serviceMap.put(key, service);
    }

    @Override
    public <T extends Service> boolean hasService(Key<T> key) {
        return getService(key) != null;
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T extends Service> T getService(Key<T> key) {
        T t = (T) serviceMap.get(key);
        if (t instanceof LazyComponent) {
            LazyComponent component = (LazyComponent) t;
            if (!component.isInitialized()) {
                component.initialize();
            }
        }
        return t;
    }

    @Override
    public <T extends Service> void withService(Key<T> key, Consumer<T> consumer) {
        T service = getService(key);
        if (service != null) {
            consumer.accept(service);
        }
    }

    @Override
    public void forEachService(Consumer<Service> consumer) {
        for (Map.Entry<Key<? extends Service>, Service> entry : serviceMap.entrySet()) {
            consumer.accept(entry.getValue());
        }
    }

    private void removeServiceIf(Predicate<Service> predicate) {
        if (predicate.getClass().getClassLoader() != Service.class.getClassLoader()) {
            throw new UnsupportedOperationException("Cannot invoke 'removeServiceIf'");
        }
        Iterator<Map.Entry<Key<? extends Service>, Service>> iterator = serviceMap.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<Key<? extends Service>, Service> next = iterator.next();
            if (predicate.test(next.getValue())) {
                iterator.remove();
            }
        }
    }
}
