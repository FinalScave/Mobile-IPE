package com.rapid.api.ext.framework;

import com.rapid.framework.LazyComponent;
import com.rapid.framework.service.AbstractService;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 支持懒加载的Service基础类封装
 */
public abstract class LazyService extends BaseService implements LazyComponent {
    protected AtomicBoolean isInitialized = new AtomicBoolean(false);

    @Override
    public boolean isInitialized() {
        return isInitialized.get();
    }

    @Override
    public void initialize() {
        if (isInitialized.get()) {
            return;
        }
        doInitialize();
        isInitialized.compareAndSet(false, true);
    }

    public abstract void doInitialize();
}
