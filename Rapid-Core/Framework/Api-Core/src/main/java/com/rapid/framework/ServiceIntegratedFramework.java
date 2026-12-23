package com.rapid.framework;

import com.rapid.framework.service.DefaultServiceIntegrator;
import com.rapid.framework.service.Service;
import com.rapid.framework.service.ServiceIntegrator;
import com.rapid.util.function.Consumer;

public abstract class ServiceIntegratedFramework extends BaseEventFramework implements ServiceIntegrator {
    private final ServiceIntegrator delegate = new DefaultServiceIntegrator();

    @Override
    public <T extends Service> void addService(Class<T> klass, T service) {
        delegate.addService(klass, service);
    }

    @Override
    public <T extends Service> boolean hasService(Class<T> klass) {
        return delegate.hasService(klass);
    }

    @Override
    public <T extends Service> T getService(Class<T> klass) {
        return delegate.getService(klass);
    }

    @Override
    public <T extends Service> void withService(Class<T> klass, Consumer<T> consumer) {
        delegate.withService(klass, consumer);
    }
}
