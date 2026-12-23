package com.rapid.framework.extension.point;

import com.rapid.framework.extension.ActivateException;

public abstract class BaseActivator<T> implements Activator<T> {
    public void assertNotNull(Object obj, String reason) throws ActivateException {
        if (obj == null) {
            throw new ActivateException(reason);
        }
    }

    public void assertConfigNotNull(Object obj, String configName) throws ActivateException {
        if (obj == null) {
            throw new ActivateException("config '" + configName + "' not found");
        }
    }

    public void assertInstanceNotNull(Object obj, String className) throws ActivateException {
        if (obj == null) {
            throw new ActivateException("Instance class '" + className + "' failed");
        }
    }

    public void assertThrow(boolean condition, String reason) throws ActivateException {
        if (condition) {
            throw new ActivateException(reason);
        }
    }
}
