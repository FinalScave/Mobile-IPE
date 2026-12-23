package com.rapid.framework;

import java.util.ArrayList;
import java.util.List;

public abstract class BaseTreeFramework<P extends Framework, C extends Framework> implements TreeFramework<P, C> {

    protected P parent;
    protected final List<C> frameworks = new ArrayList<>();
    protected C active;

    public BaseTreeFramework(P parent) {
        this.parent = parent;
    }

    @Override
    public P getParent() {
        return parent;
    }

    @Override
    public Iterable<C> getFrameworks() {
        return frameworks;
    }

    @Override
    public void setActive(C framework) {
        this.active = framework;
    }

    @Override
    public C getActive() {
        return active;
    }

    @Override
    public C getFramework(String identifier) {
        for (C framework : frameworks) {
            if (framework.getIdentifier().equals(identifier)) {
                return framework;
            }
        }
        return null;
    }

    @Override
    public void dispose() {
        frameworks.clear();
        active = null;
    }
}
