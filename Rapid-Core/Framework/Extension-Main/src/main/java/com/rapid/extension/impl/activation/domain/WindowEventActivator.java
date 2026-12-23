package com.rapid.extension.impl.activation.domain;

import com.rapid.api.framework.domain.DomainEventKeys;
import com.rapid.api.framework.domain.window.WindowEvent;
import com.rapid.extension.impl.activation.EventActivator;
import com.rapid.framework.data.Key;

public class WindowEventActivator extends EventActivator<WindowEvent> {

    @Override
    public Key<WindowEvent> getEventKey() {
        return DomainEventKeys.WINDOW;
    }
}
