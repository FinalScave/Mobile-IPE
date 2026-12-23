package com.rapid.framework;

import java.util.ArrayList;
import java.util.List;

public abstract class BaseMultiFramework<T extends Framework> implements MultiFramework<T> {

    protected final List<T> frameworks = new ArrayList<>();
    protected T active;

    @Override
    public void setActive(T framework) {
        this.active = framework;
    }

    @Override
    public T getActive() {
        return active;
    }

    @Override
    public T getFramework(String identifier) {
        for (T framework : frameworks) {
            if (framework.getIdentifier().equals(identifier)) {
                return framework;
            }
        }
        return null;
    }

    @Override
    public Iterable<T> getFrameworks() {
        return frameworks;
    }

    @Override
    public void dispose() {
        frameworks.clear();
        active = null;
    }
}
